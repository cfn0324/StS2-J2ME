package javax.microedition.rms;
import java.util.Hashtable;
public class RecordStore {
    private static final Hashtable stores = new Hashtable();
    private final java.util.Vector recs = new java.util.Vector();
    public static RecordStore openRecordStore(String name, boolean create) {
        RecordStore rs = (RecordStore) stores.get(name);
        if (rs == null) { rs = new RecordStore(); stores.put(name, rs); }
        return rs;
    }
    public int getNumRecords() { return recs.size(); }
    public byte[] getRecord(int id) { return (byte[]) recs.elementAt(id - 1); }
    public void setRecord(int id, byte[] data, int off, int len) {
        byte[] c = new byte[len]; System.arraycopy(data, off, c, 0, len);
        recs.setElementAt(c, id - 1);
    }
    public int addRecord(byte[] data, int off, int len) {
        byte[] c = new byte[len]; System.arraycopy(data, off, c, 0, len);
        recs.addElement(c);
        return recs.size();
    }
    public void closeRecordStore() {}
    public static void deleteRecordStore(String name) {}
}
