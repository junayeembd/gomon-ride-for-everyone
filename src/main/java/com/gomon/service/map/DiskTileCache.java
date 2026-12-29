package com.gomon.service.map;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import javax.imageio.ImageIO;

import org.openstreetmap.gui.jmapviewer.Tile;
import org.openstreetmap.gui.jmapviewer.interfaces.TileCache;
import org.openstreetmap.gui.jmapviewer.interfaces.TileSource;

/**
 * Small on-demand cache for JMapViewer tiles. It only stores tiles requested
 * by the visible viewport and expires them after the OSM policy minimum.
 */
public class DiskTileCache implements TileCache {

    private static final Duration MAX_AGE = Duration.ofDays(7);
    private static final int MAX_TILES = 2_000;
    private final Path cacheDirectory;

    public DiskTileCache() {
        cacheDirectory = Path.of(System.getProperty("user.home", "."),
                ".gomon", "map-tiles");
    }

    @Override
    public synchronized Tile getTile(TileSource source, int x, int y, int zoom) {
        Path file = tilePath(source, x, y, zoom);
        try {
            if (!Files.isRegularFile(file)
                    || Files.getLastModifiedTime(file).toInstant()
                            .isBefore(Instant.now().minus(MAX_AGE))) {
                return null;
            }
            BufferedImage image = ImageIO.read(file.toFile());
            return image == null ? null : new Tile(source, x, y, zoom, image);
        } catch (IOException ex) {
            return null;
        }
    }

    @Override
    public synchronized void addTile(Tile tile) {
        if (tile == null || tile.hasError() || !tile.isLoaded() || tile.getImage() == null) {
            return;
        }
        try {
            Path file = tilePath(tile.getSource(), tile.getXtile(), tile.getYtile(), tile.getZoom());
            Files.createDirectories(file.getParent());
            ImageIO.write(tile.getImage(), "png", file.toFile());
            trimCacheIfNeeded();
        } catch (IOException ignored) {
            // A cache failure must not prevent the interactive map from loading.
        }
    }

    @Override
    public synchronized int getTileCount() {
        try (var files = Files.walk(cacheDirectory)) {
            return (int) files.filter(Files::isRegularFile).count();
        } catch (IOException ex) {
            return 0;
        }
    }

    @Override
    public synchronized void clear() {
        // The application never clears this cache during normal map use.
        // Expiry and the size bound keep it recoverable and limited.
    }

    @Override
    public synchronized int getCacheSize() {
        return MAX_TILES;
    }

    private Path tilePath(TileSource source, int x, int y, int zoom) {
        String sourceId = source == null || source.getId() == null
                ? "default"
                : source.getId().replaceAll("[^A-Za-z0-9._-]", "_");
        return cacheDirectory.resolve(sourceId)
                .resolve(Integer.toString(zoom))
                .resolve(Integer.toString(x))
                .resolve(y + ".png");
    }

    private void trimCacheIfNeeded() throws IOException {
        try (var files = Files.walk(cacheDirectory)) {
            var entries = files.filter(Files::isRegularFile)
                    .map(path -> {
                        try {
                            return new FileEntry(path, Files.getLastModifiedTime(path).toMillis());
                        } catch (IOException ex) {
                            return new FileEntry(path, 0L);
                        }
                    })
                    .sorted((a, b) -> Long.compare(a.modified(), b.modified()))
                    .toList();
            for (int i = 0; i < entries.size() - MAX_TILES; i++) {
                Files.deleteIfExists(entries.get(i).path());
            }
        }
    }

    private record FileEntry(Path path, long modified) {
    }
}
