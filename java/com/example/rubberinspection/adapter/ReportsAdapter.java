package com.example.rubberinspection.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rubberinspection.R;
import com.example.rubberinspection.model.ReportModel;

import java.io.File;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    private Context context;
    private List<ReportModel> reportList;

    public ReportsAdapter(Context context, List<ReportModel> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        ReportModel report = reportList.get(position);

        holder.txtReportId.setText(report.getReportId());
        holder.txtDate.setText(report.getDate());
        holder.txtTime.setText(report.getTime());
        holder.txtStatus.setText(report.getStatus());

        // Open PDF on item click
        holder.itemView.setOnClickListener(v -> openPdf(report.getImagePath()));

        // Download / Share
        holder.btnDownload.setOnClickListener(v -> sharePdf(report.getImagePath()));
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    private void openPdf(String path) {
        File file = new File(path);
        if (file.exists()) {
            try {
                Uri uri = FileProvider.getUriForFile(context,
                        context.getPackageName() + ".provider", file);

                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(context, "Cannot open PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "File does not exist", Toast.LENGTH_SHORT).show();
        }
    }

    private void sharePdf(String path) {
        File file = new File(path);
        if (file.exists()) {
            try {
                Uri uri = FileProvider.getUriForFile(context,
                        context.getPackageName() + ".provider", file);

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("application/pdf");
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(Intent.createChooser(shareIntent, "Share report via"));
            } catch (Exception e) {
                Toast.makeText(context, "Cannot share PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "File does not exist", Toast.LENGTH_SHORT).show();
        }
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {

        TextView txtReportId, txtDate, txtTime, txtStatus, btnDownload;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            txtReportId = itemView.findViewById(R.id.txtReportId);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtTime = itemView.findViewById(R.id.txtTime);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}
