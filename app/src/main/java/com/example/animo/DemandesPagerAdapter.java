package com.example.animo;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

public class DemandesPagerAdapter extends FragmentPagerAdapter {

    private static final int NUM_PAGES = 2;
    private static final String[] TAB_TITLES = new String[]{"Mes demandes", "Adoption demandes"};

    public DemandesPagerAdapter(FragmentManager fm) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new MesDemandesFragment();
            case 1:
                return new AdoptionDemandesFragment();
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return NUM_PAGES;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return TAB_TITLES[position];
    }
}