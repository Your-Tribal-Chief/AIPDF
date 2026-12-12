package android.print;

import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;

/**
 * Drives a PrintDocumentAdapter (e.g. WebView.createPrintDocumentAdapter) straight into a PDF file,
 * without the system print dialog. Lives in android.print because the callback constructors are
 * package-visible in the framework. Must be called on the main thread.
 */
public final class AllPdfPrinter {
    public interface Done { void onDone(Throwable error); }

    private AllPdfPrinter() {}

    public static void print(final PrintDocumentAdapter adapter, final PrintAttributes attrs,
                             final ParcelFileDescriptor out, final Done done) {
        final CancellationSignal cancel = new CancellationSignal();
        try {
            adapter.onStart();
            adapter.onLayout(null, attrs, cancel, new PrintDocumentAdapter.LayoutResultCallback() {
                @Override public void onLayoutFinished(PrintDocumentInfo info, boolean changed) {
                    try {
                        adapter.onWrite(new PageRange[]{PageRange.ALL_PAGES}, out, cancel, new PrintDocumentAdapter.WriteResultCallback() {
                            @Override public void onWriteFinished(PageRange[] pages) { finish(adapter); done.onDone(null); }
                            @Override public void onWriteFailed(CharSequence error) { finish(adapter); done.onDone(new RuntimeException("Write failed: " + error)); }
                            @Override public void onWriteCancelled() { finish(adapter); done.onDone(new RuntimeException("Write cancelled")); }
                        });
                    } catch (Throwable t) { finish(adapter); done.onDone(t); }
                }
                @Override public void onLayoutFailed(CharSequence error) { finish(adapter); done.onDone(new RuntimeException("Layout failed: " + error)); }
                @Override public void onLayoutCancelled() { finish(adapter); done.onDone(new RuntimeException("Layout cancelled")); }
            }, null);
        } catch (Throwable t) {
            done.onDone(t);
        }
    }

    private static void finish(PrintDocumentAdapter a) { try { a.onFinish(); } catch (Throwable ignored) {} }
}
