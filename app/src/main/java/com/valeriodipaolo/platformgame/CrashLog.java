package com.valeriodipaolo.platformgame;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Se il gioco si chiude per un errore, prima di chiudersi ne scrive il messaggio completo in un file; al riavvio il menu lo
 * mostra, con un pulsante per copiarlo e incollarlo dove serve. Non vede i crash interni del driver grafico (codice nativo),
 * solo gli errori del gioco, compresa la memoria esaurita.
 */
final class CrashLog {
    private static final String FILE = "ultimo_errore.txt";

    /** Dove si trova il giocatore (livello, posizione, stato): finisce nel messaggio. Aggiornato dai livelli ogni mezzo secondo circa. */
    static volatile String where = "menu";

    private CrashLog() {}

    static void install(final Context ctx) {
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        if (prev instanceof Handler) return;
        Thread.setDefaultUncaughtExceptionHandler(new Handler(ctx.getApplicationContext(), prev));
    }

    private static final class Handler implements Thread.UncaughtExceptionHandler {
        private final Context ctx;
        private final Thread.UncaughtExceptionHandler prev;

        Handler(Context ctx, Thread.UncaughtExceptionHandler prev) {
            this.ctx = ctx;
            this.prev = prev;
        }

        @Override
        public void uncaughtException(Thread t, Throwable e) {
            try {
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                pw.println("Data: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ITALY).format(new Date()));
                pw.println("Telefono: " + Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
                Runtime rt = Runtime.getRuntime();
                pw.println("Memoria: usata " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " MB su " + rt.maxMemory() / 1048576 + " MB");
                pw.println("Dove: " + where);
                pw.println("Thread: " + t.getName());
                pw.println();
                e.printStackTrace(pw);
                pw.flush();
                FileOutputStream out = new FileOutputStream(new File(ctx.getFilesDir(), FILE));
                out.write(sw.toString().getBytes("UTF-8"));
                out.close();
            } catch (Throwable ignored) {
                // se non si riesce a scrivere, pazienza: il gioco si chiude come prima
            }
            if (prev != null) prev.uncaughtException(t, e);
            else System.exit(2);
        }
    }

    /** Il messaggio dell'ultimo errore, o null se non ce n'è. */
    static String read(Context ctx) {
        File f = new File(ctx.getFilesDir(), FILE);
        if (!f.exists()) return null;
        try {
            FileInputStream in = new FileInputStream(f);
            byte[] b = new byte[(int) Math.min(f.length(), 64 * 1024)];
            int n = 0, r;
            while (n < b.length && (r = in.read(b, n, b.length - n)) > 0) n += r;
            in.close();
            return new String(b, 0, n, "UTF-8");
        } catch (Throwable e) {
            return null;
        }
    }

    static void clear(Context ctx) {
        new File(ctx.getFilesDir(), FILE).delete();
    }

    /** All'avvio: se l'ultima volta il gioco si è chiuso per un errore, lo mostra (copia negli appunti o chiudi). */
    static void showIfAny(final Activity a) {
        final String text = read(a);
        if (text == null) return;
        new AlertDialog.Builder(a)
                .setTitle("L'ultima volta il gioco si è chiuso per un errore")
                .setMessage(text)
                .setPositiveButton("Copia", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Errore Robo Jump", text));
                        clear(a);
                    }
                })
                .setNegativeButton("Chiudi", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        clear(a);
                    }
                })
                .show();
    }
}
