package com.example.salesapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnQuantityChangeListener quantityChangeListener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    public ProductAdapter(List<Product> productList, OnQuantityChangeListener listener) {
        this.productList = productList;
        this.quantityChangeListener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product, quantityChangeListener);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private TextView txtProductName, txtProductPrice, txtProductDescription;
        private TextView txtQuantity, txtItemTotal;
        private Button btnMinus, btnPlus;
        private Product currentProduct;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
            txtProductDescription = itemView.findViewById(R.id.txtProductDescription);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtItemTotal = itemView.findViewById(R.id.txtItemTotal);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }

        public void bind(Product product, OnQuantityChangeListener listener) {
            this.currentProduct = product;

            // Store the product in the view tag for later retrieval
            itemView.setTag(product);

            updateDisplay();

            btnMinus.setOnClickListener(v -> {
                if (currentProduct.getQuantity() > 0) {
                    currentProduct.setQuantity(currentProduct.getQuantity() - 1);
                    updateDisplay();
                    if (listener != null) {
                        listener.onQuantityChanged();
                    }
                }
            });

            btnPlus.setOnClickListener(v -> {
                currentProduct.setQuantity(currentProduct.getQuantity() + 1);
                updateDisplay();
                if (listener != null) {
                    listener.onQuantityChanged();
                }
            });
        }

        private void updateDisplay() {
            if (currentProduct != null) {
                txtProductName.setText(currentProduct.getName());
                txtProductPrice.setText(String.format("Ksh %,.0f", currentProduct.getPrice()));
                txtProductDescription.setText(currentProduct.getDescription());
                txtQuantity.setText(String.valueOf(currentProduct.getQuantity()));
                txtItemTotal.setText(String.format("Ksh %,.0f", currentProduct.getTotalPrice()));
            }
        }
    }
}