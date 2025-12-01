package com.example.salesapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderStatusChangeListener statusChangeListener;

    public interface OnOrderStatusChangeListener {
        void onStatusChange(int orderId, String newStatus);
    }

    public OrderAdapter(List<Order> orderList, OnOrderStatusChangeListener listener) {
        this.orderList = orderList;
        this.statusChangeListener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order, statusChangeListener);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private TextView txtOrderId, txtOrderStatus, txtCustomerName, txtCustomerPhone;
        private TextView txtOrderItems, txtDeliveryAddress, txtOrderTotal, txtTimestamp;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            txtOrderId = itemView.findViewById(R.id.txtOrderId);
            txtOrderStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtCustomerName = itemView.findViewById(R.id.txtCustomerName);
            txtCustomerPhone = itemView.findViewById(R.id.txtCustomerPhone);
            txtOrderItems = itemView.findViewById(R.id.txtOrderItems);
            txtDeliveryAddress = itemView.findViewById(R.id.txtDeliveryAddress);
            txtOrderTotal = itemView.findViewById(R.id.txtOrderTotal);
            txtTimestamp = itemView.findViewById(R.id.txtTimestamp);
        }

        public void bind(Order order, OnOrderStatusChangeListener listener) {
            txtOrderId.setText("Order #" + order.getId());
            txtOrderStatus.setText(order.getStatus().toUpperCase());
            txtCustomerName.setText("Customer: " + order.getCustomerName());
            txtCustomerPhone.setText("Phone: " + order.getCustomerPhone());

            // Build order items string
            StringBuilder itemsBuilder = new StringBuilder("Items: ");
            List<OrderItem> items = order.getItems();
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                itemsBuilder.append(item.getQuantity()).append(" ").append(item.getProductName());
                if (i < items.size() - 1) {
                    itemsBuilder.append(", ");
                }
            }
            txtOrderItems.setText(itemsBuilder.toString());

            txtDeliveryAddress.setText("Address: " + order.getDeliveryAddress());
            txtOrderTotal.setText(String.format("Ksh %,.0f", order.getTotalAmount()));
            txtTimestamp.setText(order.getCreatedAt());

            // Set status background color based on status
            int statusColor = getStatusColor(order.getStatus());
            txtOrderStatus.setBackgroundColor(statusColor);

            // Add click listener for status change
            txtOrderStatus.setOnClickListener(v -> {
                String newStatus = getNextStatus(order.getStatus());
                if (listener != null) {
                    listener.onStatusChange(order.getId(), newStatus);
                }
            });
        }

        private int getStatusColor(String status) {
            switch (status.toLowerCase()) {
                case "pending":
                    return 0xFFFFA000; // Orange
                case "processing":
                    return 0xFF2196F3; // Blue
                case "completed":
                    return 0xFF4CAF50; // Green
                case "cancelled":
                    return 0xFFF44336; // Red
                default:
                    return 0xFF9E9E9E; // Gray
            }
        }

        private String getNextStatus(String currentStatus) {
            switch (currentStatus.toLowerCase()) {
                case "pending":
                    return "processing";
                case "processing":
                    return "completed";
                case "completed":
                    return "cancelled";
                case "cancelled":
                    return "pending";
                default:
                    return "pending";
            }
        }
    }
}