package aquestalk;

/**
 * AquesTalk1 JNI wrapper.
 * Keep this package and class name: the native SDK exports JNI symbols for aquestalk.AquesTalk.
 */
public final class AquesTalk {
    static {
        System.loadLibrary("AquesTalk");
    }
    public synchronized native byte[] syntheWav(String kanaText, int speed);
    public synchronized native int setDevKey(String key);
    public synchronized native int setUsrKey(String key);
}
