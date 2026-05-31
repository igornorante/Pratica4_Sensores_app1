package com.example.pratica4_sensores;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor sensorL;
    private int val_luz;
    private Sensor sensorV;
    private int val_prox;

    private LanternaHelper lanterna;

    private MotorHelper motor;
    private Intent it;
    private Switch swt_luz;

    private Switch swt_prox;

    private boolean Liga_luz;
    private boolean Liga_prox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button teste = findViewById(R.id.btn_classificar);

        teste.setOnClickListener(v -> {

            Vibrator vib =
                    (Vibrator)getSystemService(VIBRATOR_SERVICE);

            vib.vibrate(
                    VibrationEffect.createOneShot(
                            1000,
                            VibrationEffect.DEFAULT_AMPLITUDE
                    )
            );
        });


        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        sensorL = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        sensorV = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        lanterna = new LanternaHelper(this);
        motor = new MotorHelper(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(sensorL != null){
            sensorManager.registerListener(this, sensorL, SensorManager.SENSOR_DELAY_GAME);
        }

        if(sensorV != null){
            sensorManager.registerListener(this, sensorV, SensorManager.SENSOR_DELAY_GAME);
        }

        it = new Intent("CLASSIFICAR");
        swt_luz = (Switch) findViewById(R.id.swt_lanterna);
        swt_prox = (Switch) findViewById(R.id.swt_vibracao);


        Button btn_classificar = findViewById(R.id.btn_classificar);
        btn_classificar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                it.addCategory("CLASSIFICAR");
                it.putExtra("Valor_luz", val_luz);
                it.putExtra("Valor_prox", val_prox);
                startActivityForResult(it, 10);
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }


    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        Log.i("SENSOR_PRECISAO", "NOME: " + sensor.getName() + " Precisão ");
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        Toast.makeText(this, "SENSOR MUDOU", Toast.LENGTH_SHORT).show();
        Sensor s = event.sensor;

        if(s.getType() == Sensor.TYPE_LIGHT){
            val_luz = (int) event.values[0];
            Toast.makeText(this, "ENTROU LUZ", Toast.LENGTH_SHORT).show();
            Log.i("SENSOR_LUZ", " SENSOR LUZ valor: "+  val_luz);

        }
        else if(s.getType() == Sensor.TYPE_PROXIMITY){
            val_prox = (int) event.values[0];
            Toast.makeText(this, "ENTROU PROX", Toast.LENGTH_SHORT).show();
            Toast.makeText(this, "VALOR RETORNADO: " + val_prox, Toast.LENGTH_SHORT).show();
            Log.i("SENSOR_PROX", " SENSOR PROX valor: "+  val_prox);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(data == null){
            Toast.makeText(this, "Nenhum valor retornado", Toast.LENGTH_SHORT).show();
        }
        else if(requestCode == 10){
            if(resultCode == 10){
                Liga_luz = data.getBooleanExtra("Ligar_luz", false);
                swt_luz.setChecked(Liga_luz);

                Liga_prox = data.getBooleanExtra("Ligar_prox", false);
                swt_prox.setChecked(Liga_prox);

                if(Liga_luz == true){
                    lanterna.ligar();
                }
                if(Liga_prox == true){
                    Toast.makeText(this, "VAI LIGAR VIBRACAO ENTROU IF", Toast.LENGTH_SHORT).show();
                    motor.iniciarVibracao();
                }
            }
        }
    }
}