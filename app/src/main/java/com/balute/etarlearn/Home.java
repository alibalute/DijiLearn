package com.balute.etarlearn;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;


public class Home extends Fragment {

    private CallBack callback;

    private Button basic;
    private Button intermediate;
    private Button advanced;
    private Button playMode;
    private Button gameMode;
    private Button editMode;
    private Spinner songs;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof CallBack) {
            callback = (CallBack) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement Callback");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        callback = null;
    }


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.home, container, false);

        basic = (Button) view.findViewById(R.id.basic);
        intermediate = (Button) view.findViewById(R.id.intermediate);
        advanced = (Button) view.findViewById(R.id.advanced);


        intermediate.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                callback.onButtonClicked("intermediate");
            }
        });


        basic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                callback.onButtonClicked("basic");
            }
        });

        advanced.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                callback.onButtonClicked("advanced");
            }
        });

        return view;
    }

}
