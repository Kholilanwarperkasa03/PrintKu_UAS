package com.kholil.printku.util;

import android.content.ContentResolver;
import android.net.Uri;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.BufferedSink;

public class UriRequestBody extends RequestBody {
    private final ContentResolver resolver;
    private final Uri uri;
    private final long size;
    private final String mime;

    public UriRequestBody(ContentResolver resolver, Uri uri, long size) {
        this.resolver = resolver;
        this.uri = uri;
        this.size = size;
        String m = resolver.getType(uri);
        this.mime = m == null ? "application/octet-stream" : m;
    }

    @Override
    public MediaType contentType() {
        return MediaType.parse(mime);
    }

    @Override
    public long contentLength() {
        return size;
    }

    @Override
    public void writeTo(BufferedSink sink) throws IOException {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) throw new IOException("File tidak bisa dibuka");
            OutputStream out = sink.outputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            out.flush();
        }
    }
}