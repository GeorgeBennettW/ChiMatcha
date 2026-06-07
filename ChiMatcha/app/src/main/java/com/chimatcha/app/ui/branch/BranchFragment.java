package com.chimatcha.app.ui.branch;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chimatcha.app.R;
import com.chimatcha.app.ui.adapter.BranchAdapter;
import com.chimatcha.app.util.SessionManager;
import com.chimatcha.app.viewmodel.BranchViewModel;

public class BranchFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_branch, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        BranchViewModel branchVM = new ViewModelProvider(this).get(BranchViewModel.class);
        SessionManager session = new SessionManager(requireContext());

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
            Navigation.findNavController(v).popBackStack());

        RecyclerView rv = view.findViewById(R.id.rv_branches);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        int selectedId = session.getSelectedBranchId();
        BranchAdapter adapter = new BranchAdapter(selectedId, branch -> {
            session.setSelectedBranchId(branch.id);
            Navigation.findNavController(view).popBackStack();
        });
        rv.setAdapter(adapter);

        branchVM.getAll().observe(getViewLifecycleOwner(), adapter::submitList);
    }
}
