package com.Doritech.Dahua.Controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.*;

@RestController
@RequestMapping("/live")
public class LiveStreamController {

    // Path where your HLS files are stored (e.g., .m3u8 and .ts)
    private static final Path HLS_DIRECTORY = Paths.get("D:/HLS/streams");

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveHlsFile(@PathVariable String filename) throws IOException {
        Path filePath = HLS_DIRECTORY.resolve(filename).normalize();

        // ✅ Security check: prevent directory traversal (e.g., ../../)
        if (!filePath.startsWith(HLS_DIRECTORY)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(null);
        }

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        // Detect content type
        String contentType = Files.probeContentType(filePath);
        if (contentType == null) {
            // HLS files may not be detected properly — set manually
            if (filename.endsWith(".m3u8")) {
                contentType = "application/vnd.apple.mpegurl";
            } else if (filename.endsWith(".ts")) {
                contentType = "video/mp2t";
            } else {
                contentType = "application/octet-stream";
            }
        }

        // ✅ Return as streamable response
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .cacheControl(CacheControl.noCache()) // optional
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(resource);
    }
}
