package com.example.final_assignment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.final_assignment.R;
import com.example.final_assignment.bean.RecordBean;

import java.util.List;

/**
 * ListView适配器
 * 使用ViewHolder模式优化性能
 */
public class RecordAdapter extends BaseAdapter {

    private Context context;
    private List<RecordBean> recordList;
    private LayoutInflater inflater;

    public RecordAdapter(Context context, List<RecordBean> recordList) {
        this.context = context;
        this.recordList = recordList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return recordList != null ? recordList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return recordList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return recordList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        // ViewHolder模式：复用convertView
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_record_list, parent, false);
            holder = new ViewHolder();
            holder.ivIcon = convertView.findViewById(R.id.iv_icon);
            holder.tvCategory = convertView.findViewById(R.id.tv_category);
            holder.tvRemark = convertView.findViewById(R.id.tv_remark);
            holder.tvAmount = convertView.findViewById(R.id.tv_amount);
            holder.tvTime = convertView.findViewById(R.id.tv_time);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // 填充数据
        RecordBean record = recordList.get(position);
        holder.tvCategory.setText(record.getCategory());
        holder.tvRemark.setText(record.getRemark());
        holder.tvTime.setText(record.getTime());

        // 设置金额和颜色 (支出红色,收入绿色)
        if ("支出".equals(record.getType())) {
            holder.tvAmount.setText("-" + String.format("%.2f", record.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.tvAmount.setText("+" + String.format("%.2f", record.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        }

        // 设置分类图标
        holder.ivIcon.setImageResource(getCategoryIcon(record.getCategory()));

        return convertView;
    }

    /**
     * ViewHolder静态内部类
     * 减少findViewById调用次数
     */
    static class ViewHolder {
        ImageView ivIcon;
        TextView tvCategory;
        TextView tvRemark;
        TextView tvAmount;
        TextView tvTime;
    }

    /**
     * 根据分类返回对应图标
     * @param category 分类名称
     * @return 图标资源ID
     */
    private int getCategoryIcon(String category) {
        switch (category) {
            case "餐饮":
                return R.drawable.ic_food;
            case "交通":
                return R.drawable.ic_traffic;
            case "购物":
                return R.drawable.ic_shopping;
            case "娱乐":
                return R.drawable.ic_entertainment;
            case "工资":
                return R.drawable.ic_salary;
            default:
                return R.drawable.ic_other;
        }
    }

    /**
     * 更新数据列表
     * @param newList 新的数据列表
     */
    public void updateData(List<RecordBean> newList) {
        this.recordList = newList;
        notifyDataSetChanged();
    }
}