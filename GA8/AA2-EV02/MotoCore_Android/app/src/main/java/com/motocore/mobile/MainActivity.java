package com.motocore.mobile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.motocore.mobile.data.MaintenanceRecord;
import com.motocore.mobile.data.MotoCoreApiClient;
import com.motocore.mobile.data.Motorcycle;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class MainActivity extends android.app.Activity {
    private static final String PREFERENCES = "motocore_session";
    private static final String TOKEN_KEY = "access_token";
    private static final String EMAIL_KEY = "email";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<Motorcycle> motorcycles = new ArrayList<>();

    private MotoCoreApiClient api;
    private String token = "";
    private String email = "";
    private boolean registerMode;
    private Motorcycle selectedMotorcycle;
    private LinearLayout authPanel;
    private LinearLayout garagePanel;
    private EditText fullNameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private TextView authStatusMessage;
    private TextView garageStatusMessage;
    private ProgressBar progress;
    private Button authButton;
    private Button switchAuthButton;
    private TextView accountEmail;
    private TextView selectedMotorcycleTitle;
    private Button addMaintenanceButton;
    private LinearLayout motorcycleList;
    private LinearLayout maintenanceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        api = new MotoCoreApiClient(BuildConfig.API_BASE_URL);
        bindViews();
        bindActions();
        new ExtraModules(this, api, executor, () -> token, () -> selectedMotorcycle, this::loadMotorcycles).attach(garagePanel);

        var preferences = getSharedPreferences(PREFERENCES, MODE_PRIVATE);
        token = preferences.getString(TOKEN_KEY, "");
        email = preferences.getString(EMAIL_KEY, "");
        if (!TextUtils.isEmpty(token)) {
            showGarage();
            loadMotorcycles();
        } else {
            showAuthentication();
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private void bindViews() {
        authPanel = findViewById(R.id.authPanel);
        garagePanel = findViewById(R.id.garagePanel);
        fullNameInput = findViewById(R.id.fullNameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        authStatusMessage = findViewById(R.id.authStatusMessage);
        garageStatusMessage = findViewById(R.id.garageStatusMessage);
        progress = findViewById(R.id.progress);
        authButton = findViewById(R.id.authButton);
        switchAuthButton = findViewById(R.id.switchAuthButton);
        accountEmail = findViewById(R.id.accountEmail);
        selectedMotorcycleTitle = findViewById(R.id.selectedMotorcycleTitle);
        addMaintenanceButton = findViewById(R.id.addMaintenanceButton);
        motorcycleList = findViewById(R.id.motorcycleList);
        maintenanceList = findViewById(R.id.maintenanceList);
    }

    private void bindActions() {
        authButton.setOnClickListener(view -> submitAuthentication());
        switchAuthButton.setOnClickListener(view -> toggleAuthenticationMode());
        findViewById(R.id.logoutButton).setOnClickListener(view -> signOut());
        findViewById(R.id.addMotorcycleButton).setOnClickListener(view -> showMotorcycleDialog());
        addMaintenanceButton.setOnClickListener(view -> showMaintenanceDialog());
    }

    private void toggleAuthenticationMode() {
        registerMode = !registerMode;
        fullNameInput.setVisibility(registerMode ? View.VISIBLE : View.GONE);
        authButton.setText(registerMode ? R.string.register : R.string.login);
        switchAuthButton.setText(registerMode
                ? R.string.switch_to_login
                : R.string.switch_to_register);
        clearMessages();
    }

    private void submitAuthentication() {
        String enteredEmail = emailInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = passwordInput.getText().toString();
        String fullName = fullNameInput.getText().toString().trim();
        if (isBlank(enteredEmail) || isBlank(password)
                || (registerMode && isBlank(fullName))) {
            showError(getString(R.string.required_fields));
            return;
        }

        runApi(() -> registerMode
                        ? api.register(fullName, enteredEmail, password)
                        : api.login(enteredEmail, password),
                accessToken -> {
                    token = accessToken;
                    email = enteredEmail;
                    getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit()
                            .putString(TOKEN_KEY, token)
                            .putString(EMAIL_KEY, email)
                            .apply();
                    passwordInput.setText("");
                    showGarage();
                    loadMotorcycles();
                });
    }

    private void showAuthentication() {
        authPanel.setVisibility(View.VISIBLE);
        garagePanel.setVisibility(View.GONE);
    }

    private void showGarage() {
        clearMessages();
        authPanel.setVisibility(View.GONE);
        garagePanel.setVisibility(View.VISIBLE);
        accountEmail.setText(email);
    }

    private void signOut() {
        getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit().clear().apply();
        token = "";
        email = "";
        motorcycles.clear();
        selectedMotorcycle = null;
        motorcycleList.removeAllViews();
        maintenanceList.removeAllViews();
        addMaintenanceButton.setVisibility(View.GONE);
        showAuthentication();
    }

    private void loadMotorcycles() {
        runApi(() -> api.listMotorcycles(token), this::renderMotorcycles);
    }

    private void renderMotorcycles(List<Motorcycle> result) {
        motorcycles.clear();
        motorcycles.addAll(result);
        motorcycleList.removeAllViews();
        if (motorcycles.isEmpty()) {
            motorcycleList.addView(messageView(getString(R.string.empty_motorcycles)));
            selectedMotorcycle = null;
            selectedMotorcycleTitle.setText(R.string.maintenance_title);
            maintenanceList.removeAllViews();
            maintenanceList.addView(messageView(getString(R.string.select_motorcycle)));
            addMaintenanceButton.setVisibility(View.GONE);
            return;
        }

        boolean selectionExists = selectedMotorcycle != null
                && motorcycles.stream().anyMatch(item -> item.id() == selectedMotorcycle.id());
        if (!selectionExists) {
            selectedMotorcycle = motorcycles.get(0);
        } else {
            long selectedId = selectedMotorcycle.id();
            selectedMotorcycle = motorcycles.stream()
                    .filter(item -> item.id() == selectedId)
                    .findFirst()
                    .orElse(motorcycles.get(0));
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Motorcycle motorcycle : motorcycles) {
            View row = inflater.inflate(R.layout.item_motorcycle, motorcycleList, false);
            TextView name = row.findViewById(R.id.motorcycleName);
            TextView details = row.findViewById(R.id.motorcycleDetails);
            Button select = row.findViewById(R.id.selectMotorcycleButton);
            row.setTag(motorcycle.id());
            name.setText(getString(
                    R.string.motorcycle_name, motorcycle.brand(), motorcycle.model()));
            details.setText(getString(
                    R.string.motorcycle_details,
                    motorcycle.modelYear(),
                    motorcycle.plate(),
                    motorcycle.odometerKm()));
            select.setText(motorcycle.id() == selectedMotorcycle.id()
                    ? R.string.selected
                    : R.string.select);
            select.setOnClickListener(view -> selectMotorcycle(motorcycle));
            row.setOnClickListener(view -> selectMotorcycle(motorcycle));
            motorcycleList.addView(row);
        }
        selectMotorcycle(selectedMotorcycle);
    }

    private void selectMotorcycle(Motorcycle motorcycle) {
        selectedMotorcycle = motorcycle;
        selectedMotorcycleTitle.setText(getString(
                R.string.motorcycle_name, motorcycle.brand(), motorcycle.model()));
        addMaintenanceButton.setVisibility(View.VISIBLE);
        for (int index = 0; index < motorcycleList.getChildCount(); index++) {
            View row = motorcycleList.getChildAt(index);
            Button button = row.findViewById(R.id.selectMotorcycleButton);
            if (((Number) row.getTag()).longValue() == motorcycle.id()) {
                button.setText(R.string.selected);
            } else {
                button.setText(R.string.select);
            }
        }
        loadMaintenance();
    }

    private void loadMaintenance() {
        if (selectedMotorcycle == null) return;
        long motorcycleId = selectedMotorcycle.id();
        runApi(() -> api.listMaintenance(token, motorcycleId), this::renderMaintenance);
    }

    private void renderMaintenance(List<MaintenanceRecord> records) {
        maintenanceList.removeAllViews();
        if (records.isEmpty()) {
            maintenanceList.addView(messageView(getString(R.string.empty_maintenance)));
            return;
        }

        NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        LayoutInflater inflater = LayoutInflater.from(this);
        for (MaintenanceRecord record : records) {
            View row = inflater.inflate(R.layout.item_maintenance, maintenanceList, false);
            TextView category = row.findViewById(R.id.maintenanceCategory);
            TextView details = row.findViewById(R.id.maintenanceDetails);
            category.setText(record.category());
            details.setText(getString(
                    R.string.maintenance_details,
                    record.serviceDate(),
                    record.odometerKm(),
                    currency.format(record.cost()),
                    record.description()));
            maintenanceList.addView(row);
        }
    }

    private void showMotorcycleDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MotoCoreFormDialog);
        View form = LayoutInflater.from(builder.getContext()).inflate(R.layout.dialog_motorcycle, null);
        EditText brandInput = form.findViewById(R.id.brandInput);
        EditText modelInput = form.findViewById(R.id.modelInput);
        EditText yearInput = form.findViewById(R.id.yearInput);
        EditText plateInput = form.findViewById(R.id.plateInput);
        EditText odometerInput = form.findViewById(R.id.odometerInput);
        yearInput.setText(String.valueOf(LocalDate.now().getYear()));

        AlertDialog dialog = builder
                .setTitle(R.string.add_motorcycle_title)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String brand = brandInput.getText().toString().trim();
                    String model = modelInput.getText().toString().trim();
                    String plate = plateInput.getText().toString().trim().toUpperCase(Locale.ROOT);
                    try {
                        int year = Integer.parseInt(yearInput.getText().toString().trim());
                        int odometer = Integer.parseInt(odometerInput.getText().toString().trim());
                        if (isBlank(brand) || isBlank(model)) {
                            showFormError(form, R.string.brand_model_required);
                            return;
                        }
                        if (year < 1950 || year > 2100 || odometer < 0
                                || !plate.matches("[A-Z0-9-]{4,12}")) {
                            showFormError(form, R.string.invalid_motorcycle);
                            return;
                        }
                        runApi(() -> {
                            api.createMotorcycle(token, brand, model, year, plate, odometer);
                            return Boolean.TRUE;
                        }, saved -> {
                            dialog.dismiss();
                            clearMessages();
                            loadMotorcycles();
                        });
                    } catch (NumberFormatException exception) {
                        showFormError(form, R.string.invalid_motorcycle_numbers);
                    }
                }));
        dialog.show();
    }

    private void showMaintenanceDialog() {
        if (selectedMotorcycle == null) {
            showError(getString(R.string.motorcycle_required));
            return;
        }
        long motorcycleId = selectedMotorcycle.id();
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MotoCoreFormDialog);
        View form = LayoutInflater.from(builder.getContext()).inflate(R.layout.dialog_maintenance, null);
        EditText categoryInput = form.findViewById(R.id.categoryInput);
        EditText descriptionInput = form.findViewById(R.id.descriptionInput);
        EditText odometerInput = form.findViewById(R.id.odometerInput);
        EditText costInput = form.findViewById(R.id.costInput);
        odometerInput.setText(String.valueOf(selectedMotorcycle.odometerKm()));

        AlertDialog dialog = builder
                .setTitle(R.string.add_maintenance_title)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String category = categoryInput.getText().toString().trim();
                    String description = descriptionInput.getText().toString().trim();
                    try {
                        int odometer = Integer.parseInt(odometerInput.getText().toString().trim());
                        double cost = Double.parseDouble(costInput.getText().toString().trim());
                        if (isBlank(category) || isBlank(description)
                                || odometer < 0 || !Double.isFinite(cost) || cost < 0) {
                            showFormError(form, R.string.invalid_maintenance);
                            return;
                        }
                        runApi(() -> {
                            api.createMaintenance(
                                    token,
                                    motorcycleId,
                                    category,
                                    description,
                                    LocalDate.now().toString(),
                                    odometer,
                                    cost);
                            return Boolean.TRUE;
                        }, saved -> {
                            dialog.dismiss();
                            clearMessages();
                            loadMaintenance();
                        });
                    } catch (NumberFormatException exception) {
                        showFormError(form, R.string.invalid_maintenance_numbers);
                    }
                }));
        dialog.show();
    }

    private void showFormError(View form, int messageId) {
        String message = getString(messageId);
        TextView feedback = form.findViewById(R.id.formStatusMessage);
        feedback.setText(message);
        feedback.setVisibility(View.VISIBLE);
        form.post(() -> ((android.widget.ScrollView) form).smoothScrollTo(0, 0));
        showError(message);
    }

    private TextView messageView(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextColor(getResources().getColor(R.color.text_muted, getTheme()));
        text.setTextSize(13);
        text.setPadding(12, 14, 12, 14);
        return text;
    }

    private <T> void runApi(ApiOperation<T> operation, Consumer<T> onSuccess) {
        setBusy(true);
        executor.execute(() -> {
            try {
                T result = operation.run();
                mainHandler.post(() -> {
                    setBusy(false);
                    clearMessages();
                    onSuccess.accept(result);
                });
            } catch (IOException exception) {
                mainHandler.post(() -> {
                    setBusy(false);
                    showError(exception.getMessage() == null
                            ? getString(R.string.request_failed)
                            : exception.getMessage());
                });
            }
        });
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy && authPanel.getVisibility() == View.VISIBLE
                ? View.VISIBLE
                : View.GONE);
        authButton.setEnabled(!busy);
    }

    private void showError(String message) {
        TextView destination = garagePanel.getVisibility() == View.VISIBLE
                ? garageStatusMessage
                : authStatusMessage;
        destination.setText(message);
        destination.setVisibility(View.VISIBLE);
    }

    private void clearMessages() {
        authStatusMessage.setText("");
        authStatusMessage.setVisibility(View.GONE);
        garageStatusMessage.setText("");
        garageStatusMessage.setVisibility(View.GONE);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @FunctionalInterface
    private interface ApiOperation<T> {
        T run() throws IOException;
    }
}
