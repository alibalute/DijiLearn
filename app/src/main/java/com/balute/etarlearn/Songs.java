package com.balute.etarlearn;

import android.app.SearchManager;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SearchView;
import android.widget.Toast;


public class Songs extends Fragment {

    private CallBack callBack;

    private Button topSongs;
    private Button search;
    private EditText searchText;
    private SearchView searchView;
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof CallBack) {
            callBack = (CallBack) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement Callback");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        callBack = null;
    }


    @Nullable
    @Override
    public View onCreateView(final LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.songs, container, false);

        topSongs = (Button) view.findViewById(R.id.topSongs);
       // search = (Button) view.findViewById(R.id.searchButton);
        //searchText = (EditText) view.findViewById(R.id.searchText) ;
        searchView = (SearchView) view.findViewById(R.id.searchView);

        final Context context = getContext();
        SearchManager searchManager = (SearchManager) context.getSystemService(Context.SEARCH_SERVICE);


        searchView.setIconifiedByDefault(false); // Do not iconify the widget; expand it by default
        searchView.setMaxWidth(Constants.SCREEN_WIDTH);
        searchView.setQueryHint(getResources().getString(R.string.search_hint));


       searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String s) {
                if (s.isEmpty()) {
                    Toast.makeText(getActivity(), "Oops! seems like you forgot to type the song name!", Toast.LENGTH_LONG).show();
                } else {
                    boolean songExists = false;
                    String[] song_names = getResources().getStringArray(R.array.song_names);
                    for (String song: song_names) {
                        if (s.equals(song)) {
                            callBack.onButtonClicked(s);
                            songExists = true;
                            break;
                        }
                    }
                    if (!songExists) {
                        Toast.makeText(getActivity(), "Oops! seems like this song does not exist!", Toast.LENGTH_LONG).show();
                    }
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String s) {
                String[] song_names = getResources().getStringArray(R.array.song_names);
                ArrayAdapter<String> adapter = new ArrayAdapter<>(context, R.layout.message);

                for (String song : song_names) {
                    if (song.contains(s)) {
                        adapter.add(song);
                    }
                }
                return true;
            }
        });

        topSongs.setOnClickListener(new Button.OnClickListener() {

            @Override
            public void onClick(View view) {
                callBack.onButtonClicked();
            }
        });

       /* search.setOnClickListener(new Button.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = searchText.getText().toString();
                if (text.isEmpty()) {
                    Toast.makeText(getActivity(), "Oops! seems like you forgot to type the song name!", Toast.LENGTH_LONG).show();
                } else {
                    boolean songExists = false;
                    String[] song_names = getResources().getStringArray(R.array.song_names);
                    for (String song: song_names) {
                        if (text.equals(song)) {
                            callBack.onButtonClicked(text);
                            songExists = true;
                            break;
                        }
                    }
                    if (!songExists) {
                        Toast.makeText(getActivity(), "Oops! seems like this song does not exist!", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });*/

        return view;
    }
}
