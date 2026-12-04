package jp.minax.yukkurivoicetester;

/** AquesTalk1 JNI wrapper. */
public final class AquesTalk {
    static {
        System.loadLibrary("AquesTalk");
    }
    public synchronized native byte[] syntheWav(String kanaText, int speed);
    public synchronized native int setDevKey(String key);
    public synchronized native int setUsrKey(String key);
}
