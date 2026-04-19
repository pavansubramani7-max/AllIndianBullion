package com.aib.allindianbullion.ui.dealers;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.aib.allindianbullion.R;
import com.aib.allindianbullion.data.model.Dealer;
import java.util.List;

public class DealersAdapter extends RecyclerView.Adapter<DealersAdapter.VH> {

    private final List<Dealer> dealers;

    public DealersAdapter(List<Dealer> dealers) { this.dealers = dealers; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dealer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Dealer d = dealers.get(position);
        holder.tvName.setText(d.name);
        holder.tvAddress.setText(d.address);
        holder.tvPhone.setText(d.phone);
        holder.tvStatus.setText(d.isOpen ? "OPEN" : "CLOSED");
        holder.tvStatus.setTextColor(d.isOpen ? 0xFF26A65B : 0xFFE74C3C);
        holder.tvStatus.setBackgroundColor(d.isOpen ? 0x1A26A65B : 0x1AE74C3C);
        holder.tvRating.setText(String.format("★ %.1f", d.rating));
        holder.tvServices.setText(String.join(" • ", d.services));

        holder.tvPhone.setPaintFlags(holder.tvPhone.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        holder.tvPhone.setOnClickListener(v ->
                v.getContext().startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + d.phone))));

        holder.btnDirections.setOnClickListener(v -> {
            Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query="
                    + d.lat + "," + d.lng);
            v.getContext().startActivity(new Intent(Intent.ACTION_VIEW, uri));
        });
    }

    @Override public int getItemCount() { return dealers.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress, tvPhone, tvStatus, tvRating, tvServices;
        View btnDirections;
        VH(View v) {
            super(v);
            tvName       = v.findViewById(R.id.tv_dealer_name);
            tvAddress    = v.findViewById(R.id.tv_dealer_address);
            tvPhone      = v.findViewById(R.id.tv_dealer_phone);
            tvStatus     = v.findViewById(R.id.tv_dealer_status);
            tvRating     = v.findViewById(R.id.tv_dealer_rating);
            tvServices   = v.findViewById(R.id.tv_dealer_services);
            btnDirections= v.findViewById(R.id.btn_directions);
        }
    }
}
