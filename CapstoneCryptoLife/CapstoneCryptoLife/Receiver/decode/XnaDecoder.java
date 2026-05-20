package decode;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import utils.BinaryUtils;

public class XnaDecoder {

    private static final Map<String, String> MAGIC_HEADERS = new HashMap<>();

    static {
        MAGIC_HEADERS.put("txt", "TXTFILE");
        MAGIC_HEADERS.put("doc", "DOCFILE");
        MAGIC_HEADERS.put("docx", "DOCXFILE");
        MAGIC_HEADERS.put("pdf", "PDFFILE");
        MAGIC_HEADERS.put("rtf", "RTFFILE");
        MAGIC_HEADERS.put("odt", "ODTFILE");
        MAGIC_HEADERS.put("html", "HTMLFIL");
        MAGIC_HEADERS.put("htm", "HTMLFIL");
        MAGIC_HEADERS.put("epub", "EPUBFIL");
        MAGIC_HEADERS.put("jpg", "JFIFIMG");
        MAGIC_HEADERS.put("jpeg", "JFIFIMG");
        MAGIC_HEADERS.put("png", "PNGFILE");
        MAGIC_HEADERS.put("gif", "GIFFILE");
        MAGIC_HEADERS.put("bmp", "BMPFILE");
        MAGIC_HEADERS.put("tiff", "TIFFFIL");
        MAGIC_HEADERS.put("tif", "TIFFFIL");
        MAGIC_HEADERS.put("svg", "SVGFILE");
        MAGIC_HEADERS.put("psd", "PSDFILE");
        MAGIC_HEADERS.put("heic", "HEICFIL");
        MAGIC_HEADERS.put("heif", "HEICFIL");
        MAGIC_HEADERS.put("webp", "WEBPFILE");
        MAGIC_HEADERS.put("raw", "RAWFILE");
        MAGIC_HEADERS.put("mp3", "MP3FILE");
        MAGIC_HEADERS.put("wav", "WAVFILE");
        MAGIC_HEADERS.put("ogg", "OGGFILE");
        MAGIC_HEADERS.put("flac", "FLACFIL");
        MAGIC_HEADERS.put("opus", "OPUSHEAD");
        MAGIC_HEADERS.put("aac", "AACFILE");
        MAGIC_HEADERS.put("m4a", "M4AFILE");
        MAGIC_HEADERS.put("wma", "WMAFILE");
        MAGIC_HEADERS.put("mp4", "MP4FILE");
        MAGIC_HEADERS.put("avi", "AVIFILE");
        MAGIC_HEADERS.put("mov", "MOVFILE");
        MAGIC_HEADERS.put("mkv", "MKVFILE");
        MAGIC_HEADERS.put("wmv", "WMVFILE");
        MAGIC_HEADERS.put("flv", "FLVFILE");
        MAGIC_HEADERS.put("webm", "WEBMFILE");
        MAGIC_HEADERS.put("mpeg", "MPEGFIL");
        MAGIC_HEADERS.put("zip", "ZIPFILE");
        MAGIC_HEADERS.put("rar", "RARFILE");
        MAGIC_HEADERS.put("7z", "SEVZEN");
        MAGIC_HEADERS.put("tar", "TARFILE");
        MAGIC_HEADERS.put("gz", "GZFILE");
        MAGIC_HEADERS.put("bz2", "BZ2FILE");
        MAGIC_HEADERS.put("exe", "EXEFILE");
        MAGIC_HEADERS.put("dll", "DLLFILE");
        MAGIC_HEADERS.put("iso", "ISOFILE");
        MAGIC_HEADERS.put("csv", "CSVFILE");
        MAGIC_HEADERS.put("xml", "XMLFILE");
        MAGIC_HEADERS.put("json", "JSONFIL");
    }

    public static String decryptFileWithCustomPath(String xnaFilePath, String restoredBasePath) throws IOException {
        byte[] xnaBytes = Files.readAllBytes(Paths.get(xnaFilePath));

        // Read extension length
        int extLength = xnaBytes[0];
        String ext = new String(xnaBytes, 1, extLength, StandardCharsets.UTF_8);

        // Read magic header length 7
        int magicLength = 7;
        byte[] magicBytes = new byte[magicLength];
        System.arraycopy(xnaBytes, 1 + extLength, magicBytes, 0, magicLength);
        String magicHeader = new String(magicBytes, StandardCharsets.UTF_8);

        // Remaining bytes are XNA data
        int dataStart = 1 + extLength + magicLength;
        byte[] xnaData = new byte[xnaBytes.length - dataStart];
        System.arraycopy(xnaBytes, dataStart, xnaData, 0, xnaData.length);

        // Decode XNA data back to original bytes
        byte[] originalBytes = decodeXnaBytes(xnaData);

        // Prepare restored file path
        String restoredFullPath = restoredBasePath;
        if (!restoredBasePath.toLowerCase().endsWith("." + ext.toLowerCase())) {
            restoredFullPath = restoredBasePath + "." + ext;
        }

        // Write restored file
        Files.write(Paths.get(restoredFullPath), originalBytes);

        return restoredFullPath;
    }

    private static byte[] decodeXnaBytes(byte[] xnaData) throws IOException {
        String xnaStr = new String(xnaData, StandardCharsets.UTF_8);
        String binary = BinaryUtils.xnaToBinary(xnaStr); // reverse of binaryToXna
        binary = BinaryUtils.removePadding(binary, 3);
        return BinaryUtils.binaryToBytes(binary);
    }
}
