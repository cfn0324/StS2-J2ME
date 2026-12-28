import java.io.*;

public class Downgrade {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("usage: Downgrade <classes_dir>");
            System.exit(1);
        }
        File root = new File(args[0]);
        if (!root.exists()) {
            System.err.println("not found: " + root);
            System.exit(1);
        }
        int[] counter = new int[1];
        process(root, counter);
        System.out.println("Downgraded " + counter[0] + " class file(s) to version 48.");
    }

    static void process(File f, int[] counter) throws Exception {
        if (f.isDirectory()) {
            File[] fs = f.listFiles();
            for (int i = 0; fs != null && i < fs.length; i++) {
                process(fs[i], counter);
            }
            return;
        }
        if (!f.getName().endsWith(".class")) return;
        byte[] data = readFile(f);
        if (data.length < 8) return;
        int major = ((data[6] & 0xFF) << 8) | (data[7] & 0xFF);
        if (major <= 48) return;
        data[6] = 0;
        data[7] = 48;
        writeFile(f, data);
        counter[0]++;
    }

    static byte[] readFile(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            byte[] data = new byte[(int) f.length()];
            int off = 0;
            while (off < data.length) {
                int r = in.read(data, off, data.length - off);
                if (r < 0) break;
                off += r;
            }
            return data;
        } finally {
            in.close();
        }
    }

    static void writeFile(File f, byte[] data) throws Exception {
        FileOutputStream out = new FileOutputStream(f);
        try {
            out.write(data);
        } finally {
            out.close();
        }
    }
}
