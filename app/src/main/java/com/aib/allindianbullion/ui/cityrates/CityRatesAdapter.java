package com.aib.allindianbullion.ui.cityrates;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.MetalPrice;
import com.aib.allindianbullion.utils.NumberFormatter;
import java.util.List;
import java.util.Random;

public class CityRatesAdapter extends RecyclerView.Adapter<CityRatesAdapter.VH> {

    private List<String[]> states;
    private MetalPrice price;

    public CityRatesAdapter(List<String[]> states) { this.states = states; }

    public void updateData(List<String[]> states, MetalPrice price) {
        this.states = states;
        this.price = price;
        notifyDataSetChanged();
    }

    public List<String[]> getCurrentStates() { return states; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_city_rate, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        if (price == null) return;
        String[] state = states.get(position);
        int seed = state[0].hashCode();
        Random rng = new Random(seed);
        double variance = 1.0 + (rng.nextDouble() * 0.003 - 0.0015);
        double gold24k  = price.getGoldRetail999() * variance;
        double gold22k  = price.getGold10gInr("22K") * variance;
        double silver   = price.getSilverPerKgInr() * variance;
        double changeG  = (rng.nextDouble() * 1000 - 500);
        double changeS  = (rng.nextDouble() * 10000 - 5000);

        holder.tvState.setText(state[0]);
        holder.tvCity.setText("(" + state[1] + ")");
        holder.tvGold24k.setText(NumberFormatter.formatINR(gold24k));
        holder.tvGold22k.setText(NumberFormatter.formatINR(gold22k));
        holder.tvSilver.setText(NumberFormatter.formatINR(silver));
        holder.tvChangeGold.setText(NumberFormatter.formatChange(changeG));
        holder.tvChangeSilver.setText(NumberFormatter.formatChange(changeS));
        holder.tvChangeGold.setTextColor(changeG >= 0 ? 0xFF26A65B : 0xFFE74C3C);
        holder.tvChangeSilver.setTextColor(changeS >= 0 ? 0xFF26A65B : 0xFFE74C3C);
    }

    @Override public int getItemCount() { return states.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvState, tvCity, tvGold24k, tvGold22k, tvSilver, tvChangeGold, tvChangeSilver;
        VH(View v) {
            super(v);
            tvState       = v.findViewById(R.id.tv_state);
            tvCity        = v.findViewById(R.id.tv_city);
            tvGold24k     = v.findViewById(R.id.tv_gold24k);
            tvGold22k     = v.findViewById(R.id.tv_gold22k);
            tvSilver      = v.findViewById(R.id.tv_silver);
            tvChangeGold  = v.findViewById(R.id.tv_change_gold);
            tvChangeSilver= v.findViewById(R.id.tv_change_silver);
        }
    }
}
