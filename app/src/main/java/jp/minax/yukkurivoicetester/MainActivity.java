package jp.minax.yukkurivoicetester;

import android.app.Activity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import aquestalk.AquesTalk;

public class MainActivity extends Activity {
    private EditText input;
    private SeekBar speedBar;
    private TextView speedLabel;
    private TextView status;
    private File generatedWav;
    private MediaPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22));
        root.setGravity(Gravity.TOP);
        root.setBackgroundColor(0xFF10131B);

        TextView title = label("ゆっくりボイス Tester");
        title.setTextSize(25);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title);

        TextView subtitle = label("AquesTalk1 / Android");
        subtitle.setTextColor(0xFF9BA8C0);
        root.addView(subtitle);

        TextView inputLabel = label("音声記号列");
        inputLabel.setPadding(0, dp(24), 0, dp(6));
        root.addView(inputLabel);

        input = new EditText(this);
        input.setText("ユックリシテイッテネ");
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF8993A7);
        input.setHint("AquesTalkの音声記号列を入力");
        input.setMinLines(2);
        input.setTextSize(17);
        root.addView(input, matchWrap());

        speedLabel = label("速度: 100%");
        speedLabel.setPadding(0, dp(22), 0, 0);
        root.addView(speedLabel);

        speedBar = new SeekBar(this);
        speedBar.setMax(250);
        speedBar.setProgress(50);
        speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) {
                speedLabel.setText("速度: " + (value + 50) + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        root.addView(speedBar, matchWrap());

        Button generate = new Button(this);
        generate.setText("音声を生成");
        generate.setOnClickListener(v -> generateVoice());
        LinearLayout.LayoutParams bp = matchWrap();
        bp.topMargin = dp(22);
        root.addView(generate, bp);

        Button play = new Button(this);
        play.setText("再生");
        play.setOnClickListener(v -> playVoice());
        root.addView(play, matchWrap());

        status = label("準備完了");
        status.setTextColor(0xFFB8C5DC);
        status.setPadding(0, dp(18), 0, 0);
        root.addView(status);

        TextView note = label("音声記号列を入力するテストアプリです。通常の日本語文章を読みへ変換する機能はまだありません。");
        note.setTextColor(0xFF8993A7);
        note.setTextSize(12);
        note.setPadding(0, dp(18), 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void generateVoice() {
        String kana = input.getText().toString().trim();
        if (kana.isEmpty()) {
            status.setText("音声記号列を入力してください");
            return;
        }
        try {
            AquesTalk engine = new AquesTalk();
            byte[] wav = engine.syntheWav(kana, speedBar.getProgress() + 50);
            if (wav == null || wav.length < 44) {
                status.setText("音声を生成できませんでした");
                return;
            }
            generatedWav = new File(getCacheDir(), "aquestalk-output.wav");
            try (FileOutputStream out = new FileOutputStream(generatedWav)) {
                out.write(wav);
            }
            status.setText("生成完了 (" + wav.length + " bytes)");
        } catch (UnsatisfiedLinkError error) {
            status.setText("AquesTalkライブラリが未配置です。READMEを確認してください。");
        } catch (Exception error) {
            status.setText("生成エラー: " + error.getMessage());
        }
    }

    private void playVoice() {
        if (generatedWav == null || !generatedWav.exists()) {
            status.setText("先に音声を生成してください");
            return;
        }
        try {
            if (player != null) {
                player.release();
                player = null;
            }
            player = new MediaPlayer();
            player.setDataSource(generatedWav.getAbsolutePath());
            player.setOnCompletionListener(mp -> {
                mp.release();
                if (player == mp) player = null;
            });
            player.prepare();
            player.start();
            status.setText("再生中...");
        } catch (IOException error) {
            status.setText("再生エラー: " + error.getMessage());
        }
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(0xFFE4EAF5);
        view.setTextSize(15);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
