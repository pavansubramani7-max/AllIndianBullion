package com.aib.allindianbullion.ui.contact;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.Enquiry;
import com.aib.allindianbullion.data.network.FirebaseService;
import com.aib.allindianbullion.databinding.FragmentContactBinding;
import com.aib.allindianbullion.utils.Validators;
import com.google.android.material.snackbar.Snackbar;

public class ContactFragment extends DialogFragment {

    private FragmentContactBinding binding;
    private final FirebaseService firebaseService = new FirebaseService();

    private static final String[] ENQUIRY_TYPES = {
        "Gold Purchase","Silver Purchase","Gold Loan",
        "Jewellery Valuation","Hallmarking Query","Other"
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = FragmentContactBinding.inflate(inflater, container, false);
            return binding.getRoot();
        } catch (Exception e) {
            return new View(requireContext());
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (binding == null) return;
        try {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, ENQUIRY_TYPES);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerEnquiryType.setAdapter(adapter);

            binding.tvPhone.setOnClickListener(v -> open("tel:+912240900000"));
            binding.tvEmail.setOnClickListener(v -> open("mailto:info@allindiabullion.com"));
            binding.tvWebsite.setOnClickListener(v -> open("https://allindiabullion.com"));
            binding.btnWhatsapp.setOnClickListener(v -> open("https://wa.me/912240900000"));
            binding.btnInstagram.setOnClickListener(v -> open("https://instagram.com/allindiabullion"));
            binding.btnTwitter.setOnClickListener(v -> open("https://twitter.com/allindiabullion"));
            binding.btnSubmit.setOnClickListener(v -> submitForm());
        } catch (Exception e) {
            android.util.Log.e("Contact", e.getMessage());
        }
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {}
    }

    private void submitForm() {
        if (binding == null) return;
        try {
            String name    = binding.etName.getText().toString().trim();
            String phone   = binding.etPhone.getText().toString().trim();
            String email   = binding.etEmail.getText().toString().trim();
            String city    = binding.etCity.getText().toString().trim();
            String message = binding.etMessage.getText().toString().trim();
            String type    = ENQUIRY_TYPES[binding.spinnerEnquiryType.getSelectedItemPosition()];

            binding.tilName.setError(Validators.validateName(name));
            binding.tilPhone.setError(Validators.validatePhone(phone));
            binding.tilEmail.setError(Validators.validateEmail(email));
            binding.tilCity.setError(Validators.validateRequired(city, "City"));
            binding.tilMessage.setError(Validators.validateMessage(message));

            if (binding.tilName.getError() != null || binding.tilPhone.getError() != null
                    || binding.tilEmail.getError() != null || binding.tilCity.getError() != null
                    || binding.tilMessage.getError() != null) return;

            binding.btnSubmit.setEnabled(false);
            binding.progressSubmit.setVisibility(View.VISIBLE);

            firebaseService.submitEnquiry(new Enquiry(name, phone, email, city, type, message),
                    success -> {
                        if (!isAdded() || binding == null) return;
                        requireActivity().runOnUiThread(() -> {
                            binding.btnSubmit.setEnabled(true);
                            binding.progressSubmit.setVisibility(View.GONE);
                            Snackbar.make(binding.getRoot(),
                                    success ? "✓ Thank you! We'll contact you within 24 hours."
                                            : "✗ Submission failed. Please try again.",
                                    Snackbar.LENGTH_LONG)
                                    .setBackgroundTint(success ? 0xFF26A65B : 0xFFE74C3C)
                                    .show();
                        });
                    });
        } catch (Exception e) {
            android.util.Log.e("Contact", "submitForm: " + e.getMessage());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
