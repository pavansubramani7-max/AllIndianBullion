package com.aib.allindianbullion.ui.chat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.app.Dialog;
import android.view.Window;
import android.view.WindowManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.repository.ViewModelHolder;
import com.aib.allindianbullion.databinding.FragmentAiChatBinding;

public class AiChatFragment extends DialogFragment {

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            Window window = dialog.getWindow();
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                             WindowManager.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    @Override
    public int getTheme() {
        return R.style.Theme_AllIndianBullion_FullScreenDialog;
    }

    private FragmentAiChatBinding binding;
    private ChatAdapter adapter;
    private final AIBullionBot bot = new AIBullionBot();

    private static final String[] QUICK_PROMPTS = {
        "Gold price today", "Silver rate per kg", "USD/INR rate",
        "MCX gold rate", "GST on gold", "Investment tips"
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAiChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Observe live price and pass to bot
        ViewModelHolder.getInstance(requireContext())
                .priceLiveData.observe(getViewLifecycleOwner(), bot::setCurrentPrice);

        // RecyclerView — stack from end so newest messages are at bottom
        adapter = new ChatAdapter();
        LinearLayoutManager llm = new LinearLayoutManager(requireContext());
        llm.setStackFromEnd(true);
        binding.recyclerChat.setLayoutManager(llm);
        binding.recyclerChat.setAdapter(adapter);
        binding.recyclerChat.setHasFixedSize(false);

        // Welcome message
        addBotMessage("Namaste! 🙏 I'm AIBullionBot.\n\nAsk me anything about gold, silver, MCX rates, city prices, GST, or investment tips!\n\nTry the quick prompts below ↓");

        // Quick prompt chips
        setupQuickPrompts();

        // Send button
        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) { sendMessage(); return true; }
            return false;
        });

        // Clear chat
        binding.btnClear.setOnClickListener(v -> {
            adapter.clear();
            addBotMessage("Chat cleared! How can I help you? 😊");
        });

        // Close dialog
        binding.btnClose.setOnClickListener(v -> dismiss());
    }

    private void setupQuickPrompts() {
        for (String prompt : QUICK_PROMPTS) {
            com.google.android.material.chip.Chip chip =
                    new com.google.android.material.chip.Chip(requireContext());
            chip.setText(prompt);
            chip.setChipBackgroundColorResource(R.color.border_gold);
            chip.setTextColor(0xFFD4AF37);
            chip.setChipStrokeColorResource(R.color.gold_dark);
            chip.setChipStrokeWidth(1f);
            chip.setElevation(4f);
            chip.setOnClickListener(v -> processMessage(prompt));
            binding.chipGroupQuick.addView(chip);
        }
    }

    private void sendMessage() {
        String text = binding.etMessage.getText().toString().trim();
        if (text.isEmpty()) return;
        binding.etMessage.setText("");
        processMessage(text);
    }

    private void processMessage(String text) {
        adapter.addMessage(new ChatMessage(text, ChatMessage.Type.USER));
        scrollToBottom();

        adapter.addMessage(new ChatMessage("...", ChatMessage.Type.TYPING));
        scrollToBottom();

        bot.ask(text, new AIBullionBot.BotCallback() {
            @Override public void onResponse(String reply) {
                if (!isAdded() || binding == null) return;
                requireActivity().runOnUiThread(() -> {
                    adapter.removeTyping();
                    addBotMessage(reply);
                });
            }
            @Override public void onError(String fallback) {
                if (!isAdded() || binding == null) return;
                requireActivity().runOnUiThread(() -> {
                    adapter.removeTyping();
                    addBotMessage(fallback != null ? fallback
                            : "Sorry, I couldn't process that. Please try again.");
                });
            }
        });
    }

    private void addBotMessage(String text) {
        adapter.addMessage(new ChatMessage(text, ChatMessage.Type.BOT));
        scrollToBottom();
    }

    private void scrollToBottom() {
        binding.recyclerChat.post(() -> {
            int count = adapter.getItemCount();
            if (count > 0)
                binding.recyclerChat.smoothScrollToPosition(count - 1);
        });
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
