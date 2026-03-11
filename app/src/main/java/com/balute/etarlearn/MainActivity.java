package com.balute.etarlearn;


import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import com.google.android.material.tabs.TabLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements CallBack {

    Button basic;
    Button intermediate;
    Button advanced;

    private SectionsPagerAdapter mSectionsPagerAdapter;


    private ViewPager mViewPager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN );
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_main);

        View inflatedView2 = getLayoutInflater().inflate(R.layout.home, null);
        basic = (Button) inflatedView2.findViewById(R.id.basic);
        intermediate = (Button) inflatedView2.findViewById(R.id.intermediate);
        advanced = (Button) inflatedView2.findViewById(R.id.advanced);


        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // Create the adapter that will return a fragment for each of the three
        // primary sections of the activity.
        mSectionsPagerAdapter = new SectionsPagerAdapter(getSupportFragmentManager());

        // Set up the ViewPager with the sections adapter.
        mViewPager = (ViewPager) findViewById(R.id.container);
        mViewPager.setAdapter(mSectionsPagerAdapter);

        TabLayout tabLayout = (TabLayout) findViewById(R.id.tabs);
        tabLayout.setupWithViewPager(mViewPager);

        // When user selects the Home tab, open SongList so they can pick a song and reach Mode Selection
        final int[] lastSelectedPosition = { -1 };
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0) {
                    // Home tab: open song list -> mode selection (only when user switched to Home from another tab)
                    if (lastSelectedPosition[0] >= 0) {
                        startActivity(new Intent(MainActivity.this, SongList.class));
                    }
                }
                lastSelectedPosition[0] = pos;
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // User tapped the already-selected Home tab: open song list -> mode selection
                if (tab.getPosition() == 0) {
                    startActivity(new Intent(MainActivity.this, SongList.class));
                }
            }
        });

        Intent intent = getIntent();
        int tabIndex = intent.getIntExtra("tab", -1);
        if (tabIndex != -1) {
            TabLayout.Tab tab = tabLayout.getTabAt(tabIndex);
            if (tab != null) {
                tab.select();
            }
        }

        // Start app with Mode Selection using the first song (cold start only)
        if (savedInstanceState == null) {
            String[] songNames = getResources().getStringArray(R.array.song_names);
            if (songNames != null && songNames.length > 0) {
                Intent modeIntent = new Intent(MainActivity.this, ModeSelection.class);
                modeIntent.putExtra("song", songNames[0]);
                startActivity(modeIntent);
            }
        }
      //  fab.setOnClickListener(new View.OnClickListener() {
      //      @Override
      //      public void onClick(View view) {
      //          Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
      //                  .setAction("Action", null).show();
      //      }
       // });

    }

    @Override
    public void onButtonClicked() {
        Intent intent = new Intent(MainActivity.this, SongList.class);
        startActivity(intent);
    }

    @Override
    public void onButtonClicked(String s) {
        if (s.equals("basic")) {
            Intent basicIntent = new Intent(MainActivity.this, PitchDetection.class);
            startActivity(basicIntent);
        } else if (s.equals("intermediate")) {
            Intent intermediateIn = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intermediateIn);
        } else if (s.equals("advanced")) {
            Intent advancedIn = new Intent(MainActivity.this, BluetoothMidiActivity.class);
            startActivity(advancedIn);
        } else {
            Intent intent = new Intent(MainActivity.this, ModeSelection.class);
            intent.putExtra("song", s);
            startActivity(intent);
        }
    }

    @Override
    public void onButtonClicked(String s, String item) {
      //  Intent intent = new Intent(MainActivity.this, PLayActivity.class);
      //  intent.putExtra(s, item);
      //  intent.addCategory(s);
      //  startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }




    // A placeholder fragment containing a simple view.

    public static class PlaceholderFragment extends Fragment {

         // The fragment argument representing the section number for this
         // fragment.

        private static final String ARG_SECTION_NUMBER = "section_number";

        public PlaceholderFragment() {
        }


         //Returns a new instance of this fragment for the given section
        // number.

        public static PlaceholderFragment newInstance(int sectionNumber) {
            PlaceholderFragment fragment = new PlaceholderFragment();
            Bundle args = new Bundle();
            args.putInt(ARG_SECTION_NUMBER, sectionNumber);
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {
            View rootView = inflater.inflate(R.layout.fragment_main, container, false);
            TextView textView = (TextView) rootView.findViewById(R.id.section_label);
            textView.setText(getString(R.string.section_format, getArguments().getInt(ARG_SECTION_NUMBER)));
            return rootView;
        }
    }


    // A {@link FragmentPagerAdapter} that returns a fragment corresponding to
    // one of the sections/tabs/pages.

    public class SectionsPagerAdapter extends FragmentPagerAdapter {

        public SectionsPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return new Home();
                case 1:
                    return new Songs();
                case 2:
                    return new Challenges();
                case 3:
                    return new Settings();
                default:
                    return new Home();
            }
        }

        @Override
        public int getCount() {
            return 4;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            switch (position) {
                case 0:
                    return MainActivity.this.getString(R.string.tab_home);
                case 1:
                    return MainActivity.this.getString(R.string.tab_songs);
                case 2:
                    return MainActivity.this.getString(R.string.tab_challenges);
                case 3:
                    return MainActivity.this.getString(R.string.tab_settings);
                default:
                    return MainActivity.this.getString(R.string.tab_home);
            }
        }
    }

}

