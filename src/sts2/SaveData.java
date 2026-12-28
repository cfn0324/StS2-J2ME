package sts2;

import javax.microedition.rms.*;

/**
 * Persistent per-character ascension progress using J2ME RecordStore.
 * Each character has an ascension level 0-10 that must be unlocked sequentially.
 * Record format: first 5 bytes are ascension levels; bytes 5-8 are the
 * accumulated timeline score in big-endian form; byte 9 is the all-character
 * victory mask; bytes 10-14 store the highest completed ascension per
 * character. Older records remain readable and start with zero new progress.
 */
public class SaveData {
    private static final String STORE_NAME = "sts2save";
    private static byte[] data = null;

    private static void load() {
        if (data != null) return;
        data = new byte[15];
        try {
            RecordStore rs = RecordStore.openRecordStore(STORE_NAME, true);
            if (rs.getNumRecords() > 0) {
                byte[] rec = rs.getRecord(1);
                if (rec != null && rec.length >= 5) {
                    for (int i = 0; i < 5; i++) data[i] = rec[i];
                    int copy = rec.length < data.length ? rec.length : data.length;
                    if (copy >= 9) {
                        for (int i = 5; i < copy; i++) data[i] = rec[i];
                    }
                }
            }
            rs.closeRecordStore();
        } catch (Exception e) {
        }
    }

    private static void save() {
        try {
            try {
                RecordStore.deleteRecordStore(STORE_NAME);
            } catch (Exception e) {}
            RecordStore rs = RecordStore.openRecordStore(STORE_NAME, true);
            rs.addRecord(data, 0, data.length);
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public static int getAscension(int charId) {
        load();
        if (charId < 0 || charId >= 5) return 0;
        return data[charId] & 0xFF;
    }

    public static void unlockNextAscension(int charId) {
        load();
        if (charId < 0 || charId >= 5) return;
        int cur = data[charId] & 0xFF;
        if (cur < 10) {
            data[charId] = (byte)(cur + 1);
            save();
        }
    }

    public static boolean canPlay(int charId, int ascension) {
        load();
        if (charId < 0 || charId >= 5) return false;
        int unlocked = data[charId] & 0xFF;
        return ascension <= unlocked;
    }

    public static int getTimelineScore() {
        load();
        return ((data[5] & 0xFF) << 24) | ((data[6] & 0xFF) << 16)
                | ((data[7] & 0xFF) << 8) | (data[8] & 0xFF);
    }

    public static void addTimelineScore(int points) {
        if (points <= 0) return;
        load();
        long next = (long)getTimelineScore() + points;
        if (next > 9999999L) next = 9999999L;
        int value = (int)next;
        data[5] = (byte)(value >> 24);
        data[6] = (byte)(value >> 16);
        data[7] = (byte)(value >> 8);
        data[8] = (byte)value;
        save();
    }

    /** Records a completed run for timeline requirements. */
    public static void markRunVictory(int charId, int ascension) {
        load();
        if (charId < 0 || charId >= 5) return;
        data[9] = (byte)((data[9] & 0xFF) | (1 << charId));
        if (ascension > (data[10 + charId] & 0xFF)) data[10 + charId] = (byte)ascension;
        save();
    }

    public static boolean hasCompletedAllCharacters() {
        load();
        return (data[9] & 0x1F) == 0x1F;
    }

    public static boolean hasCompletedAscension(int charId, int level) {
        load();
        if (charId < 0 || charId >= 5) return false;
        return (data[10 + charId] & 0xFF) >= level;
    }
}
