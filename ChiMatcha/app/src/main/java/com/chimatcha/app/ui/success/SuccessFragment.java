package com.chimatcha.app.ui.success;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.viewmodel.OrderViewModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SuccessFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OrderViewModel orderVM = new ViewModelProvider(this).get(OrderViewModel.class);

        int orderId = getArguments() != null ? getArguments().getInt("orderId", 0) : 0;

        // Animate success icon then stagger-fade the rest
        ImageView iv = view.findViewById(R.id.iv_success);
        iv.setScaleX(0f);
        iv.setScaleY(0f);
        AnimatorSet iconSet = new AnimatorSet();
        iconSet.playTogether(
            ObjectAnimator.ofFloat(iv, View.SCALE_X, 0f, 1.1f, 1f),
            ObjectAnimator.ofFloat(iv, View.SCALE_Y, 0f, 1.1f, 1f)
        );
        iconSet.setDuration(500);
        iconSet.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                fadeIn(view.findViewById(R.id.tv_success_title),   0);
                fadeIn(view.findViewById(R.id.tv_success_subtitle), 80);
                fadeIn(view.findViewById(R.id.card_success_detail), 160);
                fadeIn(view.findViewById(R.id.btn_track),           240);
                fadeIn(view.findViewById(R.id.btn_back_menu),       320);
            }
        });
        iv.post(iconSet::start);

        if (orderId > 0) {
            orderVM.fetchById(orderId, order -> {
                if (order == null) return;
                ((TextView) view.findViewById(R.id.tv_order_number)).setText(order.orderNumber);
                ((TextView) view.findViewById(R.id.tv_branch)).setText(order.branchName);
                long pickupTime = order.pickupTimeMillis;
                String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(pickupTime));
                ((TextView) view.findViewById(R.id.tv_pickup_time)).setText("Ready by " + time);

                view.findViewById(R.id.btn_track).setOnClickListener(v -> {
                    Bundle args = new Bundle();
                    args.putInt("orderId", order.id);
                    args.putBoolean("fromSuccess", true);
                    Navigation.findNavController(v).navigate(R.id.action_success_to_track, args);
                });
            });
        }

        view.findViewById(R.id.btn_back_menu).setOnClickListener(v ->
            Navigation.findNavController(v).navigate(R.id.homeFragment));
    }

    private void fadeIn(View v, long delayMs) {
        if (v == null) return;
        v.setAlpha(0f);
        v.animate().alpha(1f).setDuration(300).setStartDelay(delayMs).start();
    }
}
