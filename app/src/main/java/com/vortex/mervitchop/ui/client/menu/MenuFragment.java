package com.vortex.mervitchop.ui.client.menu;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.models.*;
import com.vortex.mervitchop.data.models.MenuItem;
import com.vortex.mervitchop.data.repository.MenuRepository;
import com.vortex.mervitchop.databinding.FragmentMenuBinding;
import com.vortex.mervitchop.ui.adapters.*;
import com.vortex.mervitchop.ui.client.MainActivity;
import com.vortex.mervitchop.utils.CartManager;

import java.util.*;

public class MenuFragment extends Fragment {

    private FragmentMenuBinding b;
    private CategoryAdapter catAdapter;
    private MenuAdapter menuAdapter;
    private final List<Category> categories = new ArrayList<>();
    private final List<MenuItem> menuItems = new ArrayList<>();
    private MenuRepository repo;
    private ListenerRegistration catReg, menuReg;
    private String selectedCategoryId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentMenuBinding.inflate(inf, c, false);
        repo = new MenuRepository();
        setupCategories();
        setupMenu();
        loadData();
        return b.getRoot();
    }

    private void setupCategories() {
        b.rvCategories.setLayoutManager(new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false));
        catAdapter = new CategoryAdapter(categories, getContext(), cat -> {
            selectedCategoryId = "all".equals(cat.id) ? null : cat.id;
            loadMenu(selectedCategoryId);
        });
        b.rvCategories.setAdapter(catAdapter);
    }

    private void setupMenu() {
        b.rvMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        menuAdapter = new MenuAdapter(menuItems, getContext(), item -> {
            CartManager.getInstance().addItem(item);
            showAddedFeedback(item.name);
        });
        b.rvMenu.setAdapter(menuAdapter);
    }

    private void loadData() {
        b.shimmerLayout.startShimmer();
        b.shimmerLayout.setVisibility(View.VISIBLE);
        b.rvMenu.setVisibility(View.GONE);

        catReg = repo.listenCategories(new MenuRepository.OnResult<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data) {
                requireActivity().runOnUiThread(() -> {
                    categories.clear();
                    Category all = new Category("all", "Tout", "🍽️");
                    categories.add(all);
                    categories.addAll(data);
                    catAdapter.notifyDataSetChanged();
                });
            }

            @Override
            public void onError(String err) {
            }
        });
        loadMenu(null);
    }

    private void loadMenu(String catId) {
        if (menuReg != null) menuReg.remove();
        menuReg = repo.listenAvailableItems(catId,
                new MenuRepository.OnResult<List<MenuItem>>() {
                    @Override
                    public void onSuccess(List<MenuItem> data) {
                        requireActivity().runOnUiThread(() -> {
                            b.shimmerLayout.stopShimmer();
                            b.shimmerLayout.setVisibility(View.GONE);
                            b.rvMenu.setVisibility(View.VISIBLE);
                            menuItems.clear();
                            menuItems.addAll(data);
                            menuAdapter.notifyDataSetChanged();
                            b.tvEmpty.setVisibility(
                                    data.isEmpty() ? View.VISIBLE : View.GONE);
                        });
                    }

                    @Override
                    public void onError(String err) {
                        requireActivity().runOnUiThread(() -> {
                            b.shimmerLayout.stopShimmer();
                            b.shimmerLayout.setVisibility(View.GONE);
                        });
                    }
                });
    }

    private void showAddedFeedback(String name) {
        Toast.makeText(getContext(), "🛒 " + name + " ajouté",
                Toast.LENGTH_SHORT).show();
        if (getActivity() instanceof MainActivity)
            ((MainActivity) getActivity()).onCartChanged(
                    CartManager.getInstance().getTotalItems());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (catReg != null) catReg.remove();
        if (menuReg != null) menuReg.remove();
        b = null;
    }
}