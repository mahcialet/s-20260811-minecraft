package dev.marmite.sifting;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

final class ExternalAssets {
    private static final String SHA256 = "79868995cab8e0002ee27245450b24f22ed84d87296bb93fdab312d02c178cbc";

    static void addPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path original = FMLPaths.CONFIGDIR.get().resolve("create-sifting-adapted/external-assets/createsifter-1.21.1-2.3.0.jar");
        try {
            verify(original);
        } catch (IOException exception) {
            LogUtils.getLogger().error("Create Sifting artwork unavailable. Put the official Create Sifting 2.3.0 JAR at {}. {}",
                original.toAbsolutePath(), exception.getMessage());
            return;
        }
        var title = Component.literal("Create Sifting 2.3.0 artwork");
        var location = new PackLocationInfo("createsifter/external_assets", title, PackSource.BUILT_IN, Optional.empty());
        var metadata = new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
        var supplier = new Pack.ResourcesSupplier() {
            @Override public PackResources openPrimary(PackLocationInfo location) {
                return new Artwork(location, new FilePackResources.SharedZipFileAccess(original.toFile()));
            }

            @Override public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return openPrimary(location);
            }
        };
        event.addRepositorySource(consumer -> consumer.accept(new Pack(location, supplier, metadata,
            new PackSelectionConfig(true, Pack.Position.BOTTOM, true))));
    }

    private static void verify(Path path) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (var stream = new DigestInputStream(Files.newInputStream(path), digest)) {
                stream.transferTo(java.io.OutputStream.nullOutputStream());
            }
            if (!SHA256.equals(HexFormat.of().formatHex(digest.digest()))) {
                throw new IOException("SHA-256 mismatch");
            }
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static final class Artwork extends FilePackResources {
        Artwork(PackLocationInfo location, SharedZipFileAccess zip) { super(location, zip, ""); }

        private static boolean allowed(PackType type, String namespace) {
            return type == PackType.CLIENT_RESOURCES && SiftingMod.ID.equals(namespace);
        }

        @Override public Set<String> getNamespaces(PackType type) {
            return allowed(type, SiftingMod.ID) ? Set.of(SiftingMod.ID) : Set.of();
        }

        @Override public IoSupplier<InputStream> getRootResource(String... path) { return null; }

        @Override public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
            if (!allowed(type, id.getNamespace())) {
                return null;
            }
            IoSupplier<InputStream> original = super.getResource(type, id);
            return adapt(id, original);
        }

        private static IoSupplier<InputStream> adapt(Identifier id, IoSupplier<InputStream> original) {
            if (original == null || !(id.getPath().startsWith("models/block/brass_sifter/")
                    || id.getPath().equals("models/item/brass_sifter.json"))) {
                return original;
            }
            return () -> {
                try (InputStream stream = original.get()) {
                    String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                    return new ByteArrayInputStream(json.replace("\"#missing\"", "\"#particle\"")
                        .getBytes(StandardCharsets.UTF_8));
                }
            };
        }

        @Override public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
            if (allowed(type, namespace)) {
                super.listResources(type, namespace, path, (id, source) -> output.accept(id, adapt(id, source)));
            }
        }
    }
}
