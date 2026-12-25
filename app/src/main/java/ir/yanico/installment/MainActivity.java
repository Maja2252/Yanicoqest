package ir.yanico.installment;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.content.Intent;
import android.content.ClipData;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import java.io.OutputStream;
import java.util.Locale;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(16,29,58);
    private final int teal = Color.rgb(17,184,176);
    private final int ink = Color.rgb(34,48,75);
    private final int muted = Color.rgb(112,126,150);
    private EditText amountInput, rateInput, customerInput;
    private Spinner countSpinner;
    private LinearLayout resultArea, summaryArea;
    private final DecimalFormat fmt = new DecimalFormat("#,##0.##");
    private boolean updating = false;
    private static final int SAVE_IMAGE = 71, SAVE_PDF = 72, SHARE_IMAGE = 73, SHARE_PDF = 74;
    private Bitmap pendingBitmap;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(28));
        page.setBackgroundColor(Color.rgb(243,246,251));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout topHeader = new LinearLayout(this);
        topHeader.setOrientation(LinearLayout.VERTICAL);
        topHeader.setGravity(Gravity.CENTER);
        page.addView(topHeader, params(-1, dp(82)));
        TextView title = text("مرکز خدمات کسب‌وکار یانیکو", 18, navy, true);
        title.setGravity(Gravity.CENTER);
        title.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        topHeader.addView(title, params(-1, dp(42)));
        TextView subtitle = text("نرم افزار محاسبه اقساط ماهانه", 14, teal, true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        topHeader.addView(subtitle, params(-1, dp(30)));

        LinearLayout form = card();
        LinearLayout.LayoutParams cp = params(-1, -2);
        cp.topMargin = dp(20);
        page.addView(form, cp);

        form.addView(label("مبلغ کل (تومان)"));
        amountInput = edit("مثلاً ۹۰,۰۰۰,۰۰۰", InputType.TYPE_CLASS_NUMBER);
        form.addView(amountInput, params(-1, 54));

        form.addView(label("تعداد اقساط"));
        String[] counts = new String[16];
        counts[0] = "انتخاب تعداد اقساط";
        for (int i=0;i<15;i++) counts[i+1] = persian(String.valueOf(i+1)) + " قسط";
        countSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, counts);
        countSpinner.setAdapter(adapter);
        countSpinner.setSelection(0);
        styleSpinner(countSpinner);
        form.addView(countSpinner, params(-1, 50));

        form.addView(label("درصد محاسبه اقساط ماهانه"));
        rateInput = edit("۶٫۵", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        rateInput.setText("۶٫۵");
        form.addView(rateInput, params(-1, 54));

        form.addView(label("نام مشتری"));
        customerInput = edit("نام مشتری را وارد کنید", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        form.addView(customerInput, params(-1, 54));

        resultArea = new LinearLayout(this);
        resultArea.setOrientation(LinearLayout.VERTICAL);
        page.addView(resultArea, params(-1, -2));

        LinearLayout footer = card();
        LinearLayout.LayoutParams fp = params(-1, -2);
        fp.topMargin = dp(24);
        page.addView(footer, fp);
        TextView slogan = text("یانیکو، همراه دیجیتال شما", 14, navy, true);
        footer.addView(slogan);
        footer.addView(footerLine("خدمات کامپیوتر: لپ‌تاپ استوک، سخت‌افزار و ..."));
        footer.addView(footerLine("خدمات حسابداری: نمایندگی نرم‌افزار حسابداری محک، مشاوره مالی و حسابداری، آموزش و ..."));
        footer.addView(footerLine("طراحی سایت"));
        footer.addView(footerLine("مشاوره کسب‌وکار"));
        footer.addView(footerLine("نمایندگی جنرال بیمه تعاون"));
        LinearLayout footerBottom = new LinearLayout(this);
        footerBottom.setOrientation(LinearLayout.HORIZONTAL);
        footerBottom.setGravity(Gravity.CENTER_VERTICAL);
        footerBottom.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams footerBottomParams = params(-1, dp(100));
        footerBottomParams.topMargin = dp(8);
        footer.addView(footerBottom, footerBottomParams);
        LinearLayout contactDetails = new LinearLayout(this);
        contactDetails.setOrientation(LinearLayout.VERTICAL);
        contactDetails.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        footerBottom.addView(contactDetails, new LinearLayout.LayoutParams(0, -1, 1));
        contactDetails.addView(footerLink("Yanico.ir"));
        contactDetails.addView(footerLink("Mahak.Yanico.ir"));
        contactDetails.addView(footerLink("۰۳۱۹۱۰۹۸۱۲۳"));
        contactDetails.addView(footerLink("۰۹۱۳۲۶۲۶۴۳۰"));
        ImageView footerLogo = new ImageView(this);
        footerLogo.setImageResource(R.drawable.yanico_logo);
        footerLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams footerLogoParams = new LinearLayout.LayoutParams(dp(108), dp(88));
        footerLogoParams.leftMargin = dp(8);
        footerBottom.addView(footerLogo, footerLogoParams);

        amountInput.addTextChangedListener(groupingWatcher(amountInput, false));
        rateInput.addTextChangedListener(groupingWatcher(rateInput, true));
        countSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { calculate(); }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        // مبلغ کل و تعداد اقساط در شروع خالی باشند؛ محاسبه پس از ورود و انتخاب کاربر انجام می‌شود.
    }

    private void calculate() {
        if (resultArea == null || amountInput == null) return;
        resultArea.removeAllViews();
        double principal;
        double rate;
        try {
            principal = Double.parseDouble(normalize(amountInput.getText().toString()).replace(",", "").trim());
            String rateText = normalize(rateInput.getText().toString()).trim();
            if (rateText.indexOf('.') < 0 && rateText.indexOf(',') >= 0) rateText = rateText.replace(',', '.');
            else rateText = rateText.replace(",", "");
            rate = Double.parseDouble(rateText);
        } catch (Exception ex) { return; }
        int n = countSpinner.getSelectedItemPosition();
        if (principal <= 0 || rate < 0 || n < 1) return;

        double principalPart = principal / n;
        double totalInterest = 0;
        double[] interests = new double[n];
        double[] principalParts = new double[n];
        boolean balanceMethod = false;
        double remaining = principal;

        for (int i=0;i<n;i++) {
            principalParts[i] = principalPart;
            double monthRate = rate * (i+1) / 100.0;
            if (balanceMethod) {
                interests[i] = remaining * monthRate;
            } else {
                interests[i] = principalPart * monthRate;
            }
            totalInterest += interests[i];
            remaining -= principalPart;
        }
        double total = principal + totalInterest;
        double installment = total / n;

        LinearLayout tableCard = card();
        LinearLayout.LayoutParams tp = params(-1,-2);
        tp.topMargin = dp(14);
        resultArea.addView(tableCard,tp);
        tableCard.addView(text("جدول جزئیات اقساط",17,navy,true));
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setPadding(0,dp(12),0,dp(8));
        String[] heads = {"قسط","اصل","درصد","مابه‌التفاوت","اصل + مابه‌التفاوت"};
        for(String h:heads) {
            TextView t = text(h,12,muted,true);
            t.setGravity(Gravity.CENTER);
            header.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        }
        tableCard.addView(header);
        for(int i=0;i<n;i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0,dp(14),0,dp(14));
            if(i%2==0) row.setBackground(round(Color.rgb(244,247,251),8));
            String[] vals = {String.valueOf(i+1), money(principalParts[i]), persian(fmt.format(rate*(i+1)))+"٪", money(interests[i]), money(principalParts[i]+interests[i])};
            for(String val:vals) {
                TextView t = text(val,12,ink,false);
                t.setGravity(Gravity.CENTER);
                row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            }
            tableCard.addView(row);
        }
        summaryRowCount = 0;
        summaryArea = card();
        LinearLayout.LayoutParams sp = params(-1,-2);
        sp.topMargin = dp(18);
        resultArea.addView(summaryArea, sp);
        TextView summaryTitle = text("خلاصه محاسبه", 17, navy, true);
        summaryTitle.setGravity(Gravity.CENTER);
        summaryTitle.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        summaryArea.addView(summaryTitle);
        addSummary(summaryArea, "مبلغ اصل", money(principal));
        addSummary(summaryArea, "مجموع مابه‌التفاوت اقساط", money(totalInterest));
        addSummary(summaryArea, "مبلغ کل با مابه‌التفاوت", money(total));
        LinearLayout equalInstallmentBox = new LinearLayout(this);
        equalInstallmentBox.setOrientation(LinearLayout.VERTICAL);
        equalInstallmentBox.setGravity(Gravity.CENTER);
        equalInstallmentBox.setPadding(dp(12), dp(14), dp(12), dp(14));
        equalInstallmentBox.setBackground(round(Color.rgb(232,244,247), 12));
        LinearLayout.LayoutParams equalBoxParams = params(-1, -2);
        equalBoxParams.topMargin = dp(14);
        summaryArea.addView(equalInstallmentBox, equalBoxParams);
        TextView monthly = text("تعداد " + persian(String.valueOf(n)) + " قسط", 15, navy, true);
        monthly.setGravity(Gravity.CENTER);
        monthly.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        equalInstallmentBox.addView(monthly);
        TextView monthlyValue = text("هر قسط " + money(installment) + " تومان", 22, teal, true);
        monthlyValue.setGravity(Gravity.CENTER);
        monthlyValue.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        monthlyValue.setPadding(0, dp(6), 0, 0);
        equalInstallmentBox.addView(monthlyValue);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0,dp(16),0,0);
        LinearLayout.LayoutParams actionBlockParams = params(-1, -2);
        actionBlockParams.topMargin = dp(12);
        resultArea.addView(actions, actionBlockParams);
        TextView imageBtn = text("ذخیره تصویر",15,Color.WHITE,true);
        imageBtn.setGravity(Gravity.CENTER);
        imageBtn.setBackground(round(navy,12));
        TextView pdfBtn = text("ذخیره PDF",14,Color.WHITE,true);
        pdfBtn.setGravity(Gravity.CENTER);
        pdfBtn.setBackground(round(teal,12));
        TextView shareBtn = text("اشتراک‌گذاری",14,Color.WHITE,true);
        shareBtn.setGravity(Gravity.CENTER);
        shareBtn.setBackground(round(Color.rgb(38,142,104),12));
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(0,dp(52),1);
        actionParams.setMargins(dp(3),0,dp(3),0);
        actions.addView(imageBtn,actionParams);
        actions.addView(pdfBtn,actionParams);
        actions.addView(shareBtn,actionParams);
        imageBtn.setOnClickListener(v -> saveReport(SAVE_IMAGE));
        pdfBtn.setOnClickListener(v -> saveReport(SAVE_PDF));
        shareBtn.setOnClickListener(v -> chooseShareType());
    }

    private int summaryRowCount = 0;
    private void addSummary(LinearLayout box, String name, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10),dp(12),dp(10),dp(12));
        row.setBackground(round(summaryRowCount++ % 2 == 0 ? Color.rgb(232,244,247) : Color.rgb(246,248,252), 9));
        LinearLayout.LayoutParams rowParams = params(-1, -2);
        rowParams.topMargin = dp(7);
        TextView summaryText = text(value + " تومان\u00A0\u00A0\u00A0\u00A0" + name,13,ink,true);
        summaryText.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        summaryText.setTextDirection(View.TEXT_DIRECTION_RTL);
        summaryText.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        row.addView(summaryText, params(-1, -2));
        box.addView(row,rowParams);
    }

    private TextView footerLine(String value) {
        TextView t = text(value,12,muted,false);
        t.setIncludeFontPadding(false);
        t.setTextSize(12);
        t.setPadding(0,0,0,0);
        return t;
    }
    private TextView footerLink(String value) {
        TextView t = text(value,13,teal,true);
        t.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        t.setTextDirection(View.TEXT_DIRECTION_LTR);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        t.setIncludeFontPadding(false);
        t.setPadding(0,dp(1),0,0);
        return t;
    }
    private TextWatcher groupingWatcher(EditText field, boolean decimal) {
        return new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) {}
            public void afterTextChanged(Editable e) {
                if (updating) return;
                updating = true;
                String raw = normalize(e.toString()).trim();
                String out;
                if (decimal) {
                    // Accept both Persian/Arabic decimal separators and keyboards that use comma.
                    if (raw.indexOf('.') < 0 && raw.indexOf(',') >= 0) raw = raw.replace(',', '.');
                    else raw = raw.replace(",", "");
                    int dot = raw.indexOf('.');
                    String whole = dot >= 0 ? raw.substring(0,dot) : raw;
                    String fraction = dot >= 0 ? raw.substring(dot+1).replace(".","") : "";
                    out = groupDigits(whole.replaceAll("[^0-9]","")) + (dot >= 0 ? "." + fraction.replaceAll("[^0-9]","") : "");
                } else out = groupDigits(raw.replaceAll("[^0-9]",""));
                out = persian(out);
                field.setText(out);
                field.setSelection(out.length());
                updating = false;
                calculate();
            }
        };
    }
    private String groupDigits(String value) {
        if (value.length()==0) return "";
        try { return new DecimalFormat("#,##0", java.text.DecimalFormatSymbols.getInstance(Locale.US)).format(Long.parseLong(value)); }
        catch (Exception ex) { return value; }
    }
    private String persian(String value) {
        return value.replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳').replace('4','۴')
            .replace('5','۵').replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹')
            .replace('.', '٫').replace(',', '٬');
    }
    private void chooseShareType() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("نوع فایل برای اشتراک‌گذاری")
            .setItems(new String[]{"تصویر", "PDF"}, (dialog, which) -> saveReport(which == 0 ? SHARE_IMAGE : SHARE_PDF))
            .show();
    }

    private boolean isImageRequest(int type) {
        return type == SAVE_IMAGE || type == SHARE_IMAGE;
    }

    private String reportFileName() {
        String customer = customerInput == null ? "" : customerInput.getText().toString().trim();
        StringBuilder safe = new StringBuilder();
        for (int i=0; i<customer.length(); i++) {
            char ch = customer.charAt(i);
            if (ch=='/' || ch=='\\' || ch==':' || ch=='*' || ch=='?' || ch=='"' || ch=='<' || ch=='>' || ch=='|') safe.append('_');
            else if (!Character.isISOControl(ch)) safe.append(ch);
        }
        String name = safe.toString().trim().replaceAll("\\s+", " ");
        if (name.isEmpty()) name = "گزارش";
        return name + "-" + jalaliDate();
    }

    private String jalaliDate() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        int gy = c.get(java.util.Calendar.YEAR);
        int gm = c.get(java.util.Calendar.MONTH) + 1;
        int gd = c.get(java.util.Calendar.DAY_OF_MONTH);
        int[] gdm = {0,31,((gy%4==0 && gy%100!=0) || gy%400==0)?29:28,31,30,31,30,31,31,30,31,30,31};
        int gy2 = gy - 1600, gm2 = gm - 1, gd2 = gd - 1;
        long gDayNo = 365L*gy2 + (gy2+3)/4 - (gy2+99)/100 + (gy2+399)/400;
        for (int i=0;i<gm2;i++) gDayNo += gdm[i+1];
        gDayNo += gd2;
        long jDayNo = gDayNo - 79;
        long jNp = jDayNo / 12053;
        jDayNo %= 12053;
        int jy = (int)(979 + 33*jNp + 4*(jDayNo/1461));
        jDayNo %= 1461;
        if (jDayNo >= 366) {
            jy += (int)((jDayNo-1)/365);
            jDayNo = (jDayNo-1)%365;
        }
        int jm, jd;
        if (jDayNo < 186) { jm = 1 + (int)(jDayNo/31); jd = 1 + (int)(jDayNo%31); }
        else { jm = 7 + (int)((jDayNo-186)/30); jd = 1 + (int)((jDayNo-186)%30); }
        return String.format(Locale.US, "%04d%02d%02d", jy, jm, jd);
    }

    private void saveReport(int type) {
        try {
            if (summaryArea==null || summaryArea.getWidth()==0 || summaryArea.getHeight()==0) return;
            int reportWidth = Math.max(summaryArea.getWidth(), dp(340));
            int summaryTop = dp(140);
            int footerTop = summaryTop + summaryArea.getHeight() + dp(28);
            pendingBitmap = Bitmap.createBitmap(reportWidth, footerTop + dp(132), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(pendingBitmap);
            canvas.drawColor(Color.WHITE);
            drawReportText(canvas, "مرکز خدمات کسب‌وکار یانیکو", 18, navy, dp(18), dp(22), reportWidth-dp(36), Gravity.CENTER, true);
            drawReportText(canvas, "نرم افزار محاسبه اقساط ماهانه", 14, teal, dp(18), dp(52), reportWidth-dp(36), Gravity.CENTER, true);
            drawReportText(canvas, "گزارش محاسبه", 17, navy, dp(18), dp(82), reportWidth-dp(36), Gravity.CENTER, true);
            String customerName = customerInput == null ? "" : customerInput.getText().toString().trim();
            if (!customerName.isEmpty()) drawReportText(canvas, "نام مشتری: " + customerName, 13, ink, dp(18), dp(108), reportWidth-dp(36), Gravity.CENTER, true);
            canvas.save(); canvas.translate(0, summaryTop); summaryArea.draw(canvas); canvas.restore();
            int footerHeight = dp(132);
            int logoLeft = reportWidth - dp(94);
            int serviceX = dp(112);
            int serviceWidth = Math.max(dp(90), logoLeft - serviceX - dp(6));
            int contactX = dp(18);
            int contactWidth = dp(88);
            String[] services = {
                "یانیکو، همراه دیجیتال شما",
                "خدمات کامپیوتر و لپ‌تاپ",
                "نمایندگی نرم‌افزار محک",
                "مشاوره مالی و حسابداری",
                "طراحی سایت و کسب‌وکار",
                "نمایندگی بیمه تعاون"
            };
            for (int i = 0; i < services.length; i++) {
                drawFooterText(canvas, services[i], i == 0 ? 10 : 9, i == 0 ? navy : muted,
                    serviceX, footerTop + dp(5 + i * 19), serviceWidth, Gravity.RIGHT, i == 0);
            }
            String[] contacts = {"Yanico.ir", "Mahak.Yanico.ir", "۰۳۱۹۱۰۹۸۱۲۳", "۰۹۱۳۲۶۲۶۴۳۰"};
            for (int i = 0; i < contacts.length; i++) {
                drawFooterText(canvas, contacts[i], 9, i < 2 ? teal : navy,
                    contactX, footerTop + dp(19 + i * 19), contactWidth, Gravity.LEFT, true);
            }
            Bitmap reportLogo = BitmapFactory.decodeResource(getResources(), R.drawable.yanico_logo);
            if (reportLogo != null) {
                // Keep the original logo aspect ratio; fit it into a compact box without stretching.
                float maxLogoWidth = dp(76);
                float maxLogoHeight = dp(76);
                float scale = Math.min(maxLogoWidth / reportLogo.getWidth(), maxLogoHeight / reportLogo.getHeight());
                int fittedWidth = Math.max(1, Math.round(reportLogo.getWidth() * scale));
                int fittedHeight = Math.max(1, Math.round(reportLogo.getHeight() * scale));
                int logoCenterX = reportWidth - dp(18) - dp(38);
                int logoCenterY = footerTop + footerHeight / 2;
                Rect logoRect = new Rect(
                    logoCenterX - fittedWidth / 2,
                    logoCenterY - fittedHeight / 2,
                    logoCenterX + fittedWidth / 2,
                    logoCenterY + fittedHeight / 2
                );
                canvas.drawBitmap(reportLogo, null, logoRect, new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
                reportLogo.recycle();
            }
            boolean imageType = isImageRequest(type);
            if (type == SHARE_IMAGE || type == SHARE_PDF) {
                Uri shareUri = writeReportToCache(imageType);
                releasePendingReport();
                shareSavedReport(shareUri, imageType);
                return;
            }
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(imageType ? "image/png" : "application/pdf");
            intent.putExtra(Intent.EXTRA_TITLE, reportFileName() + (imageType ? ".png" : ".pdf"));
            startActivityForResult(intent,type);
        } catch(Exception ex) { Toast.makeText(this,"آماده‌سازی گزارش ناموفق بود",Toast.LENGTH_LONG).show(); }
    }
    private void drawFooterText(Canvas canvas, String value, int size, int color, int x, int y, int width, int gravity, boolean bold) {
        TextView view = text(value, size, color, bold);
        view.setSingleLine(true);
        view.setIncludeFontPadding(false);
        view.setGravity(gravity | Gravity.CENTER_VERTICAL);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        int w = Math.max(1, width), h = dp(18);
        view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                     View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, w, h);
        canvas.save();
        canvas.translate(x, y);
        view.draw(canvas);
        canvas.restore();
    }

    private void drawReportText(Canvas canvas, String value, int size, int color, int x, int y, int width, int gravity, boolean bold) {
        TextView view = text(value, size, color, bold);
        view.setGravity(gravity | Gravity.CENTER_VERTICAL);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);
        view.setPadding(dp(2), dp(2), dp(2), dp(2));
        int w = Math.max(1, width);
        view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                     View.MeasureSpec.makeMeasureSpec(dp(90), View.MeasureSpec.AT_MOST));
        view.layout(0, 0, w, view.getMeasuredHeight());
        canvas.save();
        canvas.translate(x, y);
        view.draw(canvas);
        canvas.restore();
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode != SAVE_IMAGE && requestCode != SAVE_PDF && requestCode != SHARE_IMAGE && requestCode != SHARE_PDF) return;
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            releasePendingReport();
            return;
        }
        final Uri savedUri = data.getData();
        boolean saved = false;
        PdfDocument pdf = null;
        try {
            if (pendingBitmap == null || pendingBitmap.isRecycled()) {
                throw new IllegalStateException("گزارشی برای ذخیره وجود ندارد");
            }
            try (OutputStream out = getContentResolver().openOutputStream(savedUri, "w")) {
                if (out == null) throw new java.io.IOException("امکان نوشتن فایل وجود ندارد");
                if (isImageRequest(requestCode)) {
                    saved = pendingBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    if (!saved) throw new java.io.IOException("ساخت تصویر ناموفق بود");
                } else {
                    int width = 595;
                    int height = Math.max(842, (int)(width * (double)pendingBitmap.getHeight() / pendingBitmap.getWidth()));
                    pdf = new PdfDocument();
                    PdfDocument.Page page = pdf.startPage(new PdfDocument.PageInfo.Builder(width, height, 1).create());
                    page.getCanvas().drawBitmap(pendingBitmap, null, new Rect(0, 0, width, height), new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
                    pdf.finishPage(page);
                    pdf.writeTo(out);
                    saved = true;
                }
                out.flush();
            }
        } catch (Exception ex) {
            Toast.makeText(this, "ذخیره گزارش انجام نشد: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (pdf != null) {
                try { pdf.close(); } catch (Exception ignored) {}
            }
            releasePendingReport();
        }
        if (!saved) return;

        Toast.makeText(this, "گزارش با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show();
        if (requestCode == SHARE_IMAGE || requestCode == SHARE_PDF) {
            shareSavedReport(savedUri, isImageRequest(requestCode));
            return;
        }
        String message = "فایل ذخیره شد. مایلید آن را باز کنید؟";
        new android.app.AlertDialog.Builder(this)
            .setTitle("ذخیره گزارش")
            .setMessage(message)
            .setNegativeButton("خیر", (dialog, which) -> {})
            .setPositiveButton("بله، باز کن", (dialog, which) -> openSavedReport(savedUri, requestCode))
            .setCancelable(true)
            .show();
    }

    private Uri writeReportToCache(boolean imageType) throws Exception {
        if (pendingBitmap == null || pendingBitmap.isRecycled()) {
            throw new IllegalStateException("گزارشی برای اشتراک‌گذاری وجود ندارد");
        }
        java.io.File dir = new java.io.File(getCacheDir(), "shared_reports");
        if (!dir.exists() && !dir.mkdirs()) throw new java.io.IOException("ساخت پوشه موقت ناموفق بود");
        String fileName = reportFileName() + (imageType ? ".png" : ".pdf");
        java.io.File file = new java.io.File(dir, fileName);
        try (OutputStream out = new java.io.FileOutputStream(file)) {
            if (imageType) {
                if (!pendingBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw new java.io.IOException("ساخت تصویر ناموفق بود");
                }
            } else {
                int width = 595;
                int height = Math.max(842, (int)(width * (double)pendingBitmap.getHeight() / pendingBitmap.getWidth()));
                PdfDocument document = new PdfDocument();
                try {
                    PdfDocument.Page page = document.startPage(new PdfDocument.PageInfo.Builder(width, height, 1).create());
                    page.getCanvas().drawBitmap(pendingBitmap, null, new Rect(0, 0, width, height), new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
                    document.finishPage(page);
                    document.writeTo(out);
                } finally {
                    document.close();
                }
            }
            out.flush();
        }
        return Uri.parse("content://ir.yanico.installment.share/report/" + Uri.encode(fileName));
    }

    private void shareSavedReport(Uri uri, boolean imageType) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType(imageType ? "image/png" : "application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.setClipData(ClipData.newUri(getContentResolver(), "Yanico report", uri));
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری گزارش"));
        } catch (Exception ex) {
            Toast.makeText(this, "اشتراک‌گذاری فایل ممکن نشد", Toast.LENGTH_LONG).show();
        }
    }

    private void releasePendingReport() {
        if (pendingBitmap != null) {
            if (!pendingBitmap.isRecycled()) pendingBitmap.recycle();
            pendingBitmap = null;
        }
    }

    private void openSavedReport(Uri uri, int requestCode) {
        String mime = isImageRequest(requestCode) ? "image/png" : "application/pdf";
        Intent openIntent = new Intent(Intent.ACTION_VIEW);
        openIntent.setDataAndType(uri, mime);
        openIntent.setClipData(ClipData.newUri(getContentResolver(), "Yanico report", uri));
        openIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(openIntent);
        } catch (android.content.ActivityNotFoundException firstError) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW);
                fallback.setDataAndType(uri, isImageRequest(requestCode) ? "image/*" : "application/pdf");
                fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                fallback.setClipData(ClipData.newUri(getContentResolver(), "Yanico report", uri));
                startActivity(fallback);
            } catch (Exception secondError) {
                Toast.makeText(this, "برنامه‌ای برای باز کردن این فایل پیدا نشد", Toast.LENGTH_LONG).show();
            }
        } catch (Exception ex) {
            Toast.makeText(this, "باز کردن فایل ممکن نشد", Toast.LENGTH_LONG).show();
        }
    }

    private String normalize(String s) {
        return s.replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4')
                .replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9')
                // Also accept Arabic-Indic digits returned by some Android keyboards.
                .replace('٠','0').replace('١','1').replace('٢','2').replace('٣','3').replace('٤','4')
                .replace('٥','5').replace('٦','6').replace('٧','7').replace('٨','8').replace('٩','9')
                .replace('٫','.').replace('٬',',').replace('،',',').replace(" ","");
    }
    private String money(double v) { return persian(fmt.format(Math.round(v))); }
    private EditText edit(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setTextSize(16); e.setTextColor(ink);
        e.setHint(hint); e.setInputType(type); e.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        e.setPadding(dp(12),0,dp(12),0); e.setBackground(round(Color.rgb(247,249,252),10));
        return e;
    }
    private void styleSpinner(Spinner s) {
        s.setBackground(round(Color.rgb(247,249,252),10));
        s.setPadding(dp(8),0,dp(8),0);
    }
    private TextView label(String s) {
        TextView t = text(s,13,ink,true);
        t.setPadding(0,dp(15),0,dp(7));
        return t;
    }
    private TextView text(String s,int size,int color,boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return t;
    }
    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16),dp(16),dp(16),dp(16));
        l.setBackground(round(Color.WHITE,16));
        return l;
    }
    private GradientDrawable round(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private LinearLayout.LayoutParams params(int w,int h) { return new LinearLayout.LayoutParams(w,h); }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
}
