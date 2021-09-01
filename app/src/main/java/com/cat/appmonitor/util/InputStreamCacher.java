package com.cat.appmonitor.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class InputStreamCacher {

    /**
     * 将InputStream中的字节保存到ByteArrayOutputStream中。
     */
    private ByteArrayOutputStream stream = null;

    public InputStreamCacher(InputStream inputStream) {
        if (inputStream == null)
            return;

        stream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        try {
            while ((len = inputStream.read(buffer)) > -1 ) {
                stream.write(buffer, 0, len);
            }
            stream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public InputStream getInputStream() {
        if (stream == null)
            return null;
        return new ByteArrayInputStream(stream.toByteArray());
    }
}
