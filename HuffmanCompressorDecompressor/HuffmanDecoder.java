import java.io.*;
import java.util.*;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipEntry;

class HuffmanDecoder {
    public void decompress(File zipFile) throws IOException, ClassNotFoundException {
        String baseName = zipFile.getName().replace("_compressed.zip", "");
        File huffFile = new File(zipFile.getParent(), baseName + ".huff");

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry = zis.getNextEntry();
            if (entry != null && entry.getName().endsWith(".huff")) {
                try (FileOutputStream fos = new FileOutputStream(huffFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
            }
        }

        Map<Byte, String> huffmanCodes;
        int bitLength;
        byte[] compressedBytes;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(huffFile))) {
            huffmanCodes = (Map<Byte, String>) ois.readObject();
            bitLength = (int) ois.readObject();
            compressedBytes = ois.readAllBytes();
        }

        Map<String, Byte> reverseCodes = new HashMap<>();
        for (Map.Entry<Byte, String> entry : huffmanCodes.entrySet()) {
            reverseCodes.put(entry.getValue(), entry.getKey());
        }

        BitSet bitSet = BitSet.valueOf(compressedBytes);
        StringBuilder bits = new StringBuilder();
        for (int i = 0; i < bitLength; i++) {
            bits.append(bitSet.get(i) ? '1' : '0');
        }

        List<Byte> outputBytes = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < bits.length(); i++) {
            current.append(bits.charAt(i));
            if (reverseCodes.containsKey(current.toString())) {
                outputBytes.add(reverseCodes.get(current.toString()));
                current.setLength(0);
            }
        }

        byte[] finalBytes = new byte[outputBytes.size()];
        for (int i = 0; i < outputBytes.size(); i++) {
            finalBytes[i] = outputBytes.get(i);
        }

        File outFile = new File(zipFile.getParent(), baseName + "_decompressed");
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(finalBytes);
        }

        huffFile.delete();
        System.out.println("Decompressed to: " + outFile.getAbsolutePath());
    }
}
