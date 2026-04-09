package com.example.animo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class CardPagerAdapter extends FragmentStateAdapter {

    public CardPagerAdapter(FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch(position) {
            case 0: return new FlipCardFragment(R.layout.card_front, R.layout.card_back);
            case 1: return new FlipCardFragment(R.layout.card_parcours, R.layout.card_parcours_back);
            default: return new FlipCardFragment(R.layout.card_front, R.layout.card_back);
        }
    }

    @Override
    public int getItemCount() {
        return 2; // Deux cartes
    }

    public static class FlipCardFragment extends Fragment {
        private final int frontLayout;
        private final int backLayout;
        private boolean isFront = true;
        private View frontView;
        private View backView;

        public FlipCardFragment(int frontLayout, int backLayout) {
            this.frontLayout = frontLayout;
            this.backLayout = backLayout;
        }

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            View root = inflater.inflate(R.layout.flip_card_container, container, false);

            frontView = inflater.inflate(frontLayout, container, false);
            backView = inflater.inflate(backLayout, container, false);

            ViewGroup containerView = root.findViewById(R.id.flip_container);
            containerView.addView(frontView);

            root.setOnClickListener(v -> flipCard(containerView));
            return root;
        }

        private void flipCard(ViewGroup container) {
            Animation flipOut = AnimationUtils.loadAnimation(getContext(), R.anim.flip_out);
            Animation flipIn = AnimationUtils.loadAnimation(getContext(), R.anim.flip_in);

            flipOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    container.removeAllViews();
                    if (isFront) {
                        container.addView(backView);
                    } else {
                        container.addView(frontView);
                    }
                    container.startAnimation(flipIn);
                    isFront = !isFront;
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });

            container.startAnimation(flipOut);
        }
    }
}