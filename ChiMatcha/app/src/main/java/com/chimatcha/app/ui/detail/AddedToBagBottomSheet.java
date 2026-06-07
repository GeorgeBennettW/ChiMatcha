package com.chimatcha.app.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.chimatcha.app.R;
import com.chimatcha.app.data.entity.Product;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddedToBagBottomSheet extends BottomSheetDialogFragment {
    private final Product product;
    private final int returnDestinationId;
    private final String returnButtonLabel;
    private final View.OnClickListener viewBagListener;

    public AddedToBagBottomSheet(Product product, int returnDestinationId,
                                 String returnButtonLabel,
                                 View.OnClickListener viewBagListener) {
        this.product = product;
        this.returnDestinationId = returnDestinationId;
        this.returnButtonLabel = returnButtonLabel;
        this.viewBagListener = viewBagListener;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_added, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView iv = view.findViewById(R.id.iv_product);
        TextView tvName = view.findViewById(R.id.tv_product_name);

        int resId = getResources().getIdentifier(product.imageResName, "drawable",
            requireContext().getPackageName());
        if (resId != 0) iv.setImageResource(resId);
        tvName.setText(product.name + " added to bag!");

        TextView btnContinue = view.findViewById(R.id.btn_continue);
        btnContinue.setText(returnButtonLabel);
        btnContinue.setOnClickListener(v -> {
            dismiss();
            NavController navController =
                Navigation.findNavController(requireActivity(), R.id.nav_host);
            if (!navController.popBackStack(returnDestinationId, false)) {
                navController.navigate(returnDestinationId);
            }
        });
        view.findViewById(R.id.btn_view_bag).setOnClickListener(v -> {
            dismiss();
            viewBagListener.onClick(v);
        });
    }
}
