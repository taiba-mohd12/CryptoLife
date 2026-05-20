package encode;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import utils.BinaryUtils;

public class XnaEncoder {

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

    public static void encryptText(String text, String outputXnaPath) throws IOException {
        String ext = "txt";
        byte[] xnaData = encodeToXnaBytes(text.getBytes(StandardCharsets.UTF_8));
        writeXnaFile(xnaData, ext, outputXnaPath);
    }

    public static void encryptFile(String inputFilePath, String outputXnaPath) throws IOException {
        File inputFile = new File(inputFilePath);
        String ext = getFileExtension(inputFile);
        byte[] contentBytes = Files.readAllBytes(inputFile.toPath());
        byte[] xnaData = encodeToXnaBytes(contentBytes);
        writeXnaFile(xnaData, ext, outputXnaPath);
    }

    private static byte[] encodeToXnaBytes(byte[] inputBytes) {
        String binary = BinaryUtils.bytesToBinary(inputBytes);
        String padded = BinaryUtils.padBinary(binary, 3);
        String xnaStr = BinaryUtils.binaryToXna(padded);
        return xnaStr.getBytes(StandardCharsets.UTF_8);
    }

    private static void writeXnaFile(byte[] xnaData, String ext, String outputXnaPath) throws IOException {
        String magicHeader = MAGIC_HEADERS.getOrDefault(ext.toLowerCase(), "UNKNOWN");
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outputXnaPath))) {
            bos.write(ext.length());
            bos.write(ext.getBytes(StandardCharsets.UTF_8));
            bos.write(magicHeader.getBytes(StandardCharsets.UTF_8));
            bos.write(xnaData);
            bos.flush();
        }
    }

    private static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot == -1 || lastDot == name.length() - 1) return "dat";
        return name.substring(lastDot + 1).toLowerCase();
    }
}
