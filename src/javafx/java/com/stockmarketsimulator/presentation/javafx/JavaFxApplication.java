package com.stockmarketsimulator.presentation.javafx;

import com.stockmarketsimulator.application.MarketEvents;
import com.stockmarketsimulator.application.MarketSnapshot;
import com.stockmarketsimulator.application.MarketSnapshot.AssetView;
import com.stockmarketsimulator.application.MarketSnapshot.PositionView;
import com.stockmarketsimulator.application.port.SessionFactory;
import com.stockmarketsimulator.bootstrap.Sessions;
import com.stockmarketsimulator.domain.AssetCategory;
import com.stockmarketsimulator.domain.AssetId;
import com.stockmarketsimulator.domain.Money;
import com.stockmarketsimulator.presentation.SimulatorViewModel;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** Desktop view/controller. Financial rules remain in the shared services. */
public final class JavaFxApplication extends Application {
  private final SessionFactory sessions;
  private SimulatorViewModel model;
  private MarketEvents.Subscription updates;
  private TableView<AssetView> marketTable;
  private TableView<PositionView> portfolioTable;
  private ListView<String> notifications;
  private Tab notificationTab;
  private Label balanceLabel;
  private Label equityLabel;
  private Label tickLabel;
  private Label status;
  private Label assetDetails;
  private TextField assetId;
  private TextField quantity;
  private TextField search;
  private ComboBox<String> category;
  private boolean refreshing;

  public JavaFxApplication() {
    this(Sessions::create);
  }

  public JavaFxApplication(SessionFactory sessions) {
    this.sessions = sessions;
  }

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage stage) {
    stage.setTitle("Stock Market Simulator");
    stage.setMinWidth(900);
    stage.setMinHeight(650);
    stage.setScene(scene(login(stage)));
    stage.setOnCloseRequest(event -> stop());
    stage.show();
  }

  private Scene scene(Parent root) {
    Scene scene = new Scene(root, 1100, 760);
    scene
        .getStylesheets()
        .add(
            JavaFxApplication.class
                .getResource("/com/stockmarketsimulator/dashboard.css")
                .toExternalForm());
    return scene;
  }

  private Parent login(Stage stage) {
    Label eyebrow = label("STOCK MARKET SIMULATOR", "eyebrow");
    Label title = label("Build your portfolio.", "hero");
    Label detail = label("Explore 24 instruments in a live simulation.", "muted");
    TextField username = new TextField();
    username.setId("username");
    username.setPromptText("Your name");
    TextField balance = new TextField("10000");
    balance.setId("balance");
    Label error = label("", "error");
    error.setId("login-error");
    error.setWrapText(true);
    Button start = new Button("Start simulation");
    start.setId("start-session");
    start.getStyleClass().add("primary");
    start.setMaxWidth(Double.MAX_VALUE);
    start.setOnAction(
        event -> {
          try {
            model =
                new SimulatorViewModel(
                    sessions.create(username.getText(), Money.of(balance.getText().trim())));
            stage.setScene(scene(dashboard()));
            updates =
                model.subscribe(
                    () ->
                        Platform.runLater(
                            () -> {
                              if (!model.isClosed()) refresh();
                            }));
            refresh();
            model.start();
          } catch (IllegalArgumentException invalid) {
            error.setText(invalid.getMessage());
          }
        });
    VBox card =
        new VBox(
            14,
            eyebrow,
            title,
            detail,
            new Separator(),
            label("Investor name", "field-label"),
            username,
            label("Starting cash", "field-label"),
            balance,
            start,
            error,
            label("Historical seed data · No real trades · In-memory session", "muted"));
    card.setMaxWidth(470);
    card.getStyleClass().add("login-card");
    StackPane root = new StackPane(card);
    root.setPadding(new Insets(40));
    return root;
  }

  private Parent dashboard() {
    VBox root = new VBox(20, heading(), metrics(), tabs(), tradingPanel());
    root.setPadding(new Insets(28));
    return root;
  }

  private VBox heading() {
    var snapshot = model.snapshot();
    Label title = label("Market overview", "title");
    Label subtitle = label(snapshot.username() + "  /  Historical simulation data", "muted");
    VBox heading = new VBox(5, label("STOCK MARKET SIMULATOR", "eyebrow"), title, subtitle);
    return heading;
  }

  private HBox metrics() {
    balanceLabel = label("", "metric");
    balanceLabel.setId("balance-label");
    equityLabel = label("", "metric");
    tickLabel = label("", "metric");
    HBox metrics =
        new HBox(
            16,
            metric("AVAILABLE CASH", balanceLabel),
            metric("LIQUIDATION EQUITY", equityLabel),
            metric("MARKET TICK", tickLabel));

    return metrics;
  }

  private TabPane tabs() {
    marketTable = marketTable();
    portfolioTable = portfolioTable();
    notifications = new ListView<>();
    notifications.setId("notifications-list");
    notifications.setPlaceholder(label("Dividend payments will appear here.", "muted"));
    Button read = new Button("Mark as read");
    read.setOnAction(
        e -> {
          model.markNotificationsRead();
          refresh();
        });
    VBox notificationPane = new VBox(12, read, notifications);
    VBox.setVgrow(notifications, Priority.ALWAYS);
    notificationTab = new Tab("Notifications", notificationPane);
    search = new TextField();
    search.setPromptText("Search instruments");
    search.setPrefWidth(280);
    category = new ComboBox<>();
    category.getItems().add("All markets");
    for (var value : AssetCategory.values()) category.getItems().add(value.label());
    category.setValue("All markets");
    search.textProperty().addListener((o, before, after) -> refresh());
    category.setOnAction(e -> refresh());
    HBox filters = new HBox(12, search, category);
    filters.setPadding(new Insets(0, 0, 12, 0));
    VBox marketPane = new VBox(filters, marketTable);
    VBox.setVgrow(marketTable, Priority.ALWAYS);
    TabPane tabs =
        new TabPane(
            new Tab("Market", marketPane), new Tab("Portfolio", portfolioTable), notificationTab);
    tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    VBox.setVgrow(tabs, Priority.ALWAYS);

    return tabs;
  }

  private VBox tradingPanel() {
    assetId = new TextField();
    assetId.setId("asset-id");
    assetId.setEditable(false);
    assetId.setPromptText("Select an instrument");
    assetId.setPrefWidth(190);
    quantity = new TextField("1");
    quantity.setId("quantity");
    quantity.setPrefWidth(90);
    Button buy = new Button("Buy");
    buy.setId("buy");
    buy.getStyleClass().add("primary");
    buy.setOnAction(
        e -> {
          showTradeResult(model.buy(assetId.getText(), quantity.getText()));
        });
    Button sell = new Button("Sell holding");
    sell.setId("sell");
    sell.setOnAction(
        e -> {
          showTradeResult(model.sell(assetId.getText()));
        });
    HBox commands =
        new HBox(
            12,
            label("ASSET", "field-label"),
            assetId,
            label("QUANTITY", "field-label"),
            quantity,
            buy,
            sell);
    commands.setAlignment(Pos.CENTER_LEFT);
    commands.getStyleClass().add("command-bar");
    status = label("Ready", "status");
    status.setId("status");
    status.setWrapText(true);
    assetDetails = label("Select an instrument to inspect its dividend terms.", "muted");
    assetDetails.setId("asset-details");
    return new VBox(12, commands, assetDetails, status);
  }

  private TableView<AssetView> marketTable() {
    TableView<AssetView> table = new TableView<>();
    table.setId("market-table");
    table
        .getColumns()
        .setAll(
            List.of(
                column("ID", a -> a.id().toString(), 110),
                column("INSTRUMENT", AssetView::name, 290),
                column("CATEGORY", a -> a.category().label(), 180),
                column("BUY", a -> a.buy().toPlainString(), 120),
                column("SELL", a -> a.sell().toPlainString(), 120),
                column("CHANGE", a -> a.changePercent() + "%", 110)));
    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (o, before, after) -> {
              if (!refreshing && after != null && assetId != null) selectAsset(after.id());
            });
    table.setPlaceholder(label("No instruments match your search.", "muted"));
    return table;
  }

  private TableView<PositionView> portfolioTable() {
    TableView<PositionView> table = new TableView<>();
    table.setId("portfolio-table");
    table
        .getColumns()
        .setAll(
            List.of(
                column("ID", p -> p.id().toString(), 110),
                column("INSTRUMENT", PositionView::name, 290),
                column("QUANTITY", p -> Integer.toString(p.quantity()), 120),
                column("TOTAL COST", p -> p.totalCost().toString(), 150),
                column("AVG COST", p -> p.averageCost().toPlainString(), 120),
                column("SELL VALUE", p -> p.currentValue().toString(), 140)));
    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (o, before, after) -> {
              if (!refreshing && after != null && assetId != null) selectAsset(after.id());
            });
    table.setPlaceholder(
        label("Your portfolio is empty. Select a market instrument to buy.", "muted"));
    return table;
  }

  private void selectAsset(AssetId id) {
    if (model.isClosed()) return;
    assetId.setText(id.toString());
    model.snapshot().assets().stream()
        .filter(a -> a.id().equals(id))
        .findFirst()
        .ifPresent(
            asset ->
                assetDetails.setText(
                    asset
                        .dividends()
                        .map(
                            terms ->
                                "Dividend "
                                    + terms.perShare()
                                    + " per share every "
                                    + terms.interval()
                                    + " ticks")
                        .orElse("No scheduled dividend for this instrument.")));
  }

  private void showTradeResult(boolean succeeded) {
    status.getStyleClass().removeAll("status", "error");
    status.getStyleClass().add(succeeded ? "status" : "error");
    refresh();
  }

  private void refresh() {
    if (model == null || model.isClosed()) return;
    MarketSnapshot snapshot = model.snapshot();
    balanceLabel.setText(snapshot.balance().toString());
    Money equity = snapshot.balance();
    for (var position : snapshot.positions()) equity = equity.plus(position.currentValue());
    equityLabel.setText(equity.toString());
    tickLabel.setText(Long.toString(snapshot.tick()));
    var selectedAsset = marketTable.getSelectionModel().getSelectedItem();
    var selectedPosition = portfolioTable.getSelectionModel().getSelectedItem();
    String query = search.getText().toLowerCase(Locale.ROOT).trim();
    refreshing = true;
    try {
      marketTable
          .getItems()
          .setAll(
              snapshot.assets().stream()
                  .filter(
                      a ->
                          category.getValue().equals("All markets")
                              || a.category().label().equals(category.getValue()))
                  .filter(a -> (a.id() + " " + a.name()).toLowerCase(Locale.ROOT).contains(query))
                  .toList());
      if (selectedAsset != null)
        marketTable.getItems().stream()
            .filter(a -> a.id().equals(selectedAsset.id()))
            .findFirst()
            .ifPresent(a -> marketTable.getSelectionModel().select(a));
      portfolioTable.getItems().setAll(snapshot.positions());
      if (selectedPosition != null)
        portfolioTable.getItems().stream()
            .filter(p -> p.id().equals(selectedPosition.id()))
            .findFirst()
            .ifPresent(p -> portfolioTable.getSelectionModel().select(p));
    } finally {
      refreshing = false;
    }
    notifications.getItems().setAll(model.notifications().stream().map(n -> n.message()).toList());
    notificationTab.setText("Notifications (" + model.unread() + ")");
    status.setText(model.status());
  }

  private static <T> TableColumn<T, String> column(
      String name, Function<T, String> value, double width) {
    TableColumn<T, String> column = new TableColumn<>(name);
    column.setPrefWidth(width);
    column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
    return column;
  }

  private static Label label(String text, String style) {
    Label label = new Label(text);
    label.getStyleClass().add(style);
    return label;
  }

  private static VBox metric(String name, Label value) {
    VBox card = new VBox(10, label(name, "field-label"), value);
    card.getStyleClass().add("metric-card");
    HBox.setHgrow(card, Priority.ALWAYS);
    card.setMaxWidth(Double.MAX_VALUE);
    return card;
  }

  @Override
  public void stop() {
    if (updates != null) updates.close();
    if (model != null) model.close();
  }
}
