package com.balute.etarlearn;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;

public class BluetoothMidiActivity extends AppCompatActivity implements MessageCallBack{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_midi);

        if (savedInstanceState == null) {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            BlutoothMidiFragment btMidiFragment = new BlutoothMidiFragment();
            transaction.replace(R.id.btMidiFragment, btMidiFragment);
            transaction.commit();
        }

        Button play = (Button) findViewById(R.id.play);
        play.setOnClickListener(new Button.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent play = new Intent(BluetoothMidiActivity.this, PLayActivity.class);
                startActivity(play);
            }
        });
    }


    @Override
    public void onNOTE_ONRead(int n, int v, int s, int d,long startT) {

    }

    @Override
    public void onNOTE_OFFRead(int eT, int n) {

    }
}
