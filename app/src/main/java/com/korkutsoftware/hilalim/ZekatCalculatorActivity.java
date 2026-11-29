package com.korkutsoftware.hilalim;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.google.android.material.chip.Chip;
import com.korkutsoftware.hilalim.util.AppCalculators;

import java.util.Locale;

public class ZekatCalculatorActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_zekat_calculator);
        applySystemBarInsets(findViewById(android.R.id.content));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        View cardZekat = findViewById(R.id.card_zekat_form);
        View cardFitre = findViewById(R.id.card_fitre_form);
        Chip chipZekat = findViewById(R.id.chip_mode_zekat);
        Chip chipFitre = findViewById(R.id.chip_mode_fitre);
        TextView txtResult = findViewById(R.id.txt_result);

        chipZekat.setOnClickListener(v -> {
            cardZekat.setVisibility(View.VISIBLE);
            cardFitre.setVisibility(View.GONE);
            txtResult.setText(R.string.zekat_result_initial);
        });
        chipFitre.setOnClickListener(v -> {
            cardZekat.setVisibility(View.GONE);
            cardFitre.setVisibility(View.VISIBLE);
            txtResult.setText(R.string.zekat_result_initial);
        });

        EditText etCash = findViewById(R.id.et_cash);
        EditText etForex = findViewById(R.id.et_forex);
        EditText etGold = findViewById(R.id.et_gold);
        EditText etGoldPrice = findViewById(R.id.et_gold_price);
        EditText etSilver = findViewById(R.id.et_silver);
        EditText etSilverPrice = findViewById(R.id.et_silver_price);
        EditText etTradeGoods = findViewById(R.id.et_trade_goods);
        EditText etDebts = findViewById(R.id.et_debts);

        findViewById(R.id.btn_calculate).setOnClickListener(v -> {
            Double cash = parseDoubleSafe(getText(etCash), 0.0);
            Double forex = parseDoubleSafe(getText(etForex), 0.0);
            Double gold = parseDoubleSafe(getText(etGold), 0.0);
            Double goldPrice = parseDoubleSafe(getText(etGoldPrice), 3000.0);
            Double silver = parseDoubleSafe(getText(etSilver), 0.0);
            Double silverPrice = parseDoubleSafe(getText(etSilverPrice), 38.0);
            Double trade = parseDoubleSafe(getText(etTradeGoods), 0.0);
            Double debts = parseDoubleSafe(getText(etDebts), 0.0);

            if (cash == null || forex == null || gold == null || goldPrice == null
                    || silver == null || silverPrice == null || trade == null || debts == null
                    || cash < 0 || forex < 0 || gold < 0 || goldPrice <= 0
                    || silver < 0 || silverPrice < 0 || trade < 0 || debts < 0) {
                Toast.makeText(this, R.string.zekat_invalid_input, Toast.LENGTH_SHORT).show();
                return;
            }

            AppCalculators.DetailedZekatResult res = AppCalculators.calculateDetailedZekat(
                    cash, forex, gold, goldPrice, silver, silverPrice, trade, debts);

            if (res.isEligible) {
                txtResult.setText(String.format(
                        Locale.getDefault(),
                        getString(R.string.zekat_detailed_result_eligible),
                        res.netWealth, res.nisapThreshold, res.zekatAmount
                ));
            } else {
                txtResult.setText(String.format(
                        Locale.getDefault(),
                        getString(R.string.zekat_detailed_result_below),
                        res.netWealth, res.nisapThreshold
                ));
            }
        });

        EditText etPersons = findViewById(R.id.et_fitre_persons);
        EditText etDays = findViewById(R.id.et_fitre_days);
        EditText etFitreAmount = findViewById(R.id.et_fitre_amount);

        findViewById(R.id.btn_calculate_fitre).setOnClickListener(v -> {
            Double p = parseDoubleSafe(getText(etPersons), 1.0);
            Double d = parseDoubleSafe(getText(etDays), 1.0);
            Double amt = parseDoubleSafe(getText(etFitreAmount), 180.0);
            if (p == null || d == null || amt == null || p < 1 || d < 1 || amt <= 0) {
                Toast.makeText(this, R.string.zekat_invalid_input, Toast.LENGTH_SHORT).show();
                return;
            }
            double total = AppCalculators.calculateFitreFidye(p.intValue(), d.intValue(), amt);
            txtResult.setText(String.format(Locale.getDefault(), getString(R.string.fitre_result_format), total));
        });
    }

    private String getText(EditText et) {
        return et != null && et.getText() != null ? et.getText().toString() : "";
    }

    private Double parseDoubleSafe(String raw, double defaultValue) {
        String trimmed = raw.trim().replace(',', '.');
        if (trimmed.isEmpty()) return defaultValue;
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
