
const API_BASE = "/api/v1";

const API_ENDPOINTS = {
    shipments: `${API_BASE}/shipments`,
    expenses: `${API_BASE}/expenses`,
    fuel: `${API_BASE}/fuel-records`,
    routes: `${API_BASE}/routes`,
    vehicles: `${API_BASE}/vehicles`,
    drivers: `${API_BASE}/drivers`,
    operationalExpenses: `${API_BASE}/operational-expenses`,
    anomalies: `${API_BASE}/cost-anomalies`,
    deliveries: `${API_BASE}/deliveries`,
    revenues: `${API_BASE}/revenues`
};

let costChartInstance = null;
let shipmentChartInstance = null;
let expenseChartInstance = null;

let dashboardData = {
    shipments: [],
    expenses: [],
    fuel: [],
    routes: [],
    vehicles: [],
    drivers: [],
    operationalExpenses: [],
    anomalies: [],
    deliveries: [],
    revenues: []
};

// SAFE NUMBER
function safeNumber(value) {
    const number = Number(value);
    return Number.isFinite(number) ? number : 0;
}

// CURRENCY FORMAT
function formatCurrency(value) {
    return "₹" + safeNumber(value).toLocaleString("en-IN", {
        maximumFractionDigits: 2
    });
}

// SAFE HTML
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// CALCULATE TOTAL
function calculateTotal(records, field) {
    return records.reduce(
        (sum, item) => sum + safeNumber(item[field]),
        0
    );
}

// FETCH API
async function fetchModule(name, url) {
    const response = await fetch(url);

    if (!response.ok) {
        throw new Error(`${name} API returned ${response.status}`);
    }

    const data = await response.json();

    if (!Array.isArray(data)) {
        throw new Error(`${name} API did not return a list`);
    }

    return data.filter(item =>
        item !== null &&
        typeof item === "object" &&
        !Array.isArray(item)
    );
}

// LOAD ALL MODULES
async function loadDashboard() {

    const names = Object.keys(API_ENDPOINTS);

    const results = await Promise.allSettled(
        names.map(name => fetchModule(name, API_ENDPOINTS[name]))
    );

    const failedModules = [];

    names.forEach((name, index) => {

        const result = results[index];

        if (result.status === "fulfilled") {

            dashboardData[name] = result.value;

            console.log(`SUCCESS: ${name}`, result.value.length);

        } else {

            dashboardData[name] = [];

            failedModules.push(name);

            console.error(`FAILED: ${name}`, result.reason);
        }
    });

    updateDashboard(dashboardData);

    renderCharts(dashboardData);

    updateInsight(dashboardData);

    // NEW: LIVE COST INTELLIGENCE
    generateCostIntelligence(dashboardData.shipments);

    console.log("LOGIWISE DASHBOARD ANALYTICS");

    console.table(getAnalytics(dashboardData));

    if (failedModules.length > 0) {
        console.warn("Failed modules:", failedModules);
    }
}

// CALCULATE DASHBOARD ANALYTICS
function getAnalytics(data) {

    const shipmentCount = data.shipments.length;

    const estimatedCost = calculateTotal(
        data.shipments, "estimatedCost"
    );

    const actualCost = calculateTotal(
        data.shipments, "actualCost"
    );

    const shipmentVariance = actualCost - estimatedCost;

    const fuelTotal = calculateTotal(
        data.fuel, "totalCost"
    );

    const operationalTotal = calculateTotal(
        data.operationalExpenses, "amount"
    );

    const activeVehicles = data.vehicles.filter(
        item => String(item.vehicleStatus || "").toUpperCase() === "ACTIVE"
    ).length;

    const activeDrivers = data.drivers.filter(
        item => String(item.driverStatus || "").toUpperCase() === "ACTIVE"
    ).length;

    const onTimeDeliveries = data.deliveries.filter(
        item => String(item.deliveryStatus || "").toUpperCase() === "ON_TIME"
    ).length;

    const deliveryCount = data.deliveries.length;

    const onTimeRate = deliveryCount > 0
        ? (onTimeDeliveries / deliveryCount) * 100
        : 0;

    const anomalyCount = data.anomalies.length;

    const anomalyExcess = calculateTotal(
        data.anomalies, "excessAmount"
    );

    const revenueTotal = calculateTotal(
        data.revenues, "revenueAmount"
    );

    const profitTotal = calculateTotal(
        data.revenues, "profit"
    );

    const generalExpense = calculateTotal(
        data.expenses, "amount"
    );

    return {
        shipmentCount,
        estimatedCost,
        actualCost,
        shipmentVariance,
        fuelTotal,
        operationalTotal,
        activeVehicles,
        activeDrivers,
        deliveryCount,
        onTimeDeliveries,
        onTimeRate,
        anomalyCount,
        anomalyExcess,
        revenueTotal,
        profitTotal,
        generalExpense
    };
}

// UPDATE ALL KPI CARDS
function updateDashboard(data) {

    const metrics = getAnalytics(data);

    setText("totalShipments", metrics.shipmentCount);
    setText("estimatedCost", formatCurrency(metrics.estimatedCost));
    setText("actualCost", formatCurrency(metrics.actualCost));
    setText("costDifference", formatCurrency(metrics.shipmentVariance));

    setText("fuelTotal", formatCurrency(metrics.fuelTotal));

    setText(
        "operationalTotal",
        formatCurrency(metrics.operationalTotal)
    );

    setText("activeVehicles", metrics.activeVehicles);
    setText("activeDrivers", metrics.activeDrivers);

    setText(
        "onTimeRate",
        `${metrics.onTimeRate.toFixed(1)}%`
    );

    setText(
        "deliveryCount",
        `${metrics.onTimeDeliveries} on-time out of ${metrics.deliveryCount} deliveries`
    );

    setText("anomalyCount", metrics.anomalyCount);

    setText(
        "anomalyExcess",
        `${formatCurrency(metrics.anomalyExcess)} excess recorded`
    );

    setText("revenueTotal", formatCurrency(metrics.revenueTotal));
    setText("profitTotal", formatCurrency(metrics.profitTotal));

    // COST VARIANCE DESCRIPTION
    const percentage = metrics.estimatedCost > 0
        ? (metrics.shipmentVariance / metrics.estimatedCost) * 100
        : 0;

    const percentageElement = document.querySelector(
        ".kpi-card.green small"
    );

    if (percentageElement) {
        percentageElement.textContent =
            `${Math.abs(percentage).toFixed(1)}% ${
                metrics.shipmentVariance >= 0 ? "above" : "below"
            } estimate`;
    }

    renderRecentShipments(data.shipments);
}

// SAFE DOM UPDATE
function setText(id, value) {

    const element = document.getElementById(id);

    if (element) {
        element.textContent = value;
    }
}

// RECENT SHIPMENTS
function renderRecentShipments(shipments) {

    const table = document.getElementById("shipmentTable");

    if (!table) return;

    if (shipments.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="5">No shipment records available.</td>
            </tr>
        `;
        return;
    }

    const recent = [...shipments]
        .sort((a, b) =>
            new Date(b.createdAt || 0) - new Date(a.createdAt || 0)
        )
        .slice(0, 5);

    table.innerHTML = recent.map(item => {

        const status = String(item.status || "UNKNOWN");

        return `
            <tr>
                <td><strong>${escapeHTML(item.shipmentCode || "N/A")}</strong></td>
                <td>
                    ${escapeHTML(item.origin || "Unknown")}
                    → ${escapeHTML(item.destination || "Unknown")}
                </td>
                <td>${safeNumber(item.distanceKm).toLocaleString("en-IN")} km</td>
                <td>${formatCurrency(item.actualCost)}</td>
                <td>
                    <span class="status-badge transit">
                        ${escapeHTML(status)}
                    </span>
                </td>
            </tr>
        `;
    }).join("");
}

// DYNAMIC COST INSIGHT
function updateInsight(data) {

    const metrics = getAnalytics(data);

    const heading = document.querySelector(".insight-panel h3");
    const paragraph = document.querySelector(".insight-panel p");
    const link = document.querySelector(".insight-panel a");

    if (!heading || !paragraph) return;

    if (metrics.anomalyCount > 0) {

        heading.textContent =
            `${metrics.anomalyCount} potential cost anomaly detected`;

        paragraph.textContent =
            `The system recorded ${metrics.anomalyCount} potential cost overrun(s), ` +
            `with a combined excess of ${formatCurrency(metrics.anomalyExcess)}. ` +
            `Review these records before drawing conclusions.`;

        if (link) {
            link.textContent = "Investigate →";
            link.href = "/pages/leakage.html";
        }

    } else {

        heading.textContent = "Logistics operations overview";

        paragraph.textContent =
            `Your system tracks ${metrics.shipmentCount} shipments, ` +
            `${metrics.activeVehicles} active vehicles and ` +
            `${metrics.activeDrivers} active drivers. ` +
            `Continue monitoring logistics costs and delivery performance.`;
    }
}

// RENDER ALL THREE CHARTS
function renderCharts(data) {

    if (typeof Chart === "undefined") {
        console.error("Chart.js did not load.");
        return;
    }

    const metrics = getAnalytics(data);

    const costCanvas = document.getElementById("costChart");
    const shipmentCanvas = document.getElementById("shipmentChart");
    const expenseCanvas = document.getElementById("expenseChart");

    // DESTROY OLD CHARTS
    if (costChartInstance) {
        costChartInstance.destroy();
        costChartInstance = null;
    }

    if (shipmentChartInstance) {
        shipmentChartInstance.destroy();
        shipmentChartInstance = null;
    }

    if (expenseChartInstance) {
        expenseChartInstance.destroy();
        expenseChartInstance = null;
    }

    // CHART 1: ESTIMATED VS ACTUAL COST
    if (costCanvas) {

        costChartInstance = new Chart(costCanvas, {

            type: "bar",

            data: {
                labels: ["Estimated Cost", "Actual Cost"],

                datasets: [{
                    label: "Shipment Cost (₹)",

                    data: [
                        metrics.estimatedCost,
                        metrics.actualCost
                    ],

                    backgroundColor: ["#8a65ed", "#ff9b68"],
                    borderRadius: 10,
                    barThickness: 48
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,

                plugins: {
                    legend: { display: false }
                },

                scales: {
                    y: {
                        beginAtZero: true,
                        grid: { color: "#f0f1f6" }
                    },

                    x: {
                        grid: { display: false }
                    }
                }
            }
        });
    }

    // CHART 2: SHIPMENT STATUS
    if (shipmentCanvas) {

        const statusCounts = {};

        data.shipments.forEach(item => {

            const status = String(item.status || "UNKNOWN");

            statusCounts[status] =
                (statusCounts[status] || 0) + 1;
        });

        shipmentChartInstance = new Chart(shipmentCanvas, {

            type: "doughnut",

            data: {
                labels: Object.keys(statusCounts),

                datasets: [{
                    data: Object.values(statusCounts),

                    backgroundColor: [
                        "#8055ed",
                        "#21c99a",
                        "#ffab65",
                        "#52a9f5",
                        "#f16d9a"
                    ],

                    borderWidth: 3,
                    borderColor: "#ffffff"
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: "68%",

                plugins: {
                    legend: {
                        position: "bottom",

                        labels: {
                            usePointStyle: true,
                            padding: 16
                        }
                    }
                }
            }
        });
    }

    // CHART 3: EXPENSE BREAKDOWN
    if (expenseCanvas) {

        const fuelExpense = metrics.fuelTotal;
        const operationalExpense = metrics.operationalTotal;
        const generalExpense = metrics.generalExpense;

        expenseChartInstance = new Chart(expenseCanvas, {

            type: "doughnut",

            data: {
                labels: [
                    "Fuel Records",
                    "Operational Expenses",
                    "General Expenses"
                ],

                datasets: [{
                    data: [
                        fuelExpense,
                        operationalExpense,
                        generalExpense
                    ],

                    backgroundColor: [
                        "#8055ed",
                        "#21c99a",
                        "#52a9f5"
                    ],

                    borderWidth: 3,
                    borderColor: "#ffffff"
                }]
            },

            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: "62%",

                plugins: {
                    legend: {
                        position: "bottom",

                        labels: {
                            usePointStyle: true,
                            padding: 14
                        }
                    },

                    tooltip: {
                        callbacks: {
                            label: function(context) {
                                return context.label + ": " +
                                    formatCurrency(context.raw);
                            }
                        }
                    }
                }
            }
        });
    }
}

// ==========================================
// LIVE COST INTELLIGENCE ENGINE
// ==========================================

function generateCostIntelligence(shipments) {

    const container = document.getElementById("costIntelligence");

    if (!container) {
        console.warn("Cost Intelligence section not found in HTML.");
        return;
    }

    if (!shipments || shipments.length === 0) {

        container.innerHTML = `
            <div class="intelligence-card">
                <h3>Cost Intelligence</h3>
                <p>No shipment data available for analysis.</p>
            </div>
        `;

        return;
    }

    let totalEstimated = 0;
    let totalActual = 0;

    const overruns = [];
    const savings = [];

    shipments.forEach(shipment => {

        const estimated = safeNumber(shipment.estimatedCost);
        const actual = safeNumber(shipment.actualCost);

        totalEstimated += estimated;
        totalActual += actual;

        const difference = actual - estimated;

        if (difference > 0) {

            overruns.push({
                id: shipment.shipmentCode || shipment.id || "Shipment",
                difference: difference
            });

        } else if (difference < 0) {

            savings.push({
                id: shipment.shipmentCode || shipment.id || "Shipment",
                difference: Math.abs(difference)
            });
        }
    });

    const variance = totalActual - totalEstimated;

    const percentage = totalEstimated > 0
        ? (variance / totalEstimated) * 100
        : 0;

    let status = "Costs within estimate";
    let statusColor = "#21c99a";

    let recommendation =
        "Continue monitoring shipment expenses.";

    if (variance > 0) {

        status = "Cost overrun detected";
        statusColor = "#ff9b68";

        recommendation =
            "Review fuel, toll and route expenses to identify possible savings.";

    } else if (variance < 0) {

        status = "Below estimated cost";
        statusColor = "#21c99a";

        recommendation =
            "Current shipments are operating below their estimated budget.";
    }

    const highestOverrun = overruns.length
        ? overruns.reduce((a, b) =>
            a.difference > b.difference ? a : b
        )
        : null;

    container.innerHTML = `

        <div class="intelligence-card">

            <div class="intelligence-heading">

                <div>
                    <span class="intelligence-label">
                        LOGIWISE INTELLIGENCE ENGINE
                    </span>

                    <h3>Live Cost Intelligence</h3>

                    <p>
                        Automated analysis of recorded shipment costs
                    </p>
                </div>

                <span style="
                    background:${statusColor}20;
                    color:${statusColor};
                    padding:9px 14px;
                    border-radius:20px;
                    font-weight:700;
                    font-size:12px;
                ">
                    ${status}
                </span>

            </div>

            <div class="intelligence-metrics">

                <div>
                    <small>Estimated Cost</small>
                    <h2>${formatCurrency(totalEstimated)}</h2>
                </div>

                <div>
                    <small>Actual Cost</small>
                    <h2>${formatCurrency(totalActual)}</h2>
                </div>

                <div>
                    <small>Cost Variance</small>

                    <h2 style="color:${statusColor}">
                        ${formatCurrency(Math.abs(variance))}
                    </h2>

                    <small>
                        ${
                            variance > 0
                                ? "Above estimate"
                                : variance < 0
                                    ? "Below estimate"
                                    : "On estimate"
                        }
                    </small>
                </div>

                <div>
                    <small>Variance Percentage</small>
                    <h2>${Math.abs(percentage).toFixed(1)}%</h2>
                </div>

            </div>

            <div class="intelligence-recommendation">

                <h4>Recommended Action</h4>

                <p>${recommendation}</p>

                ${
                    highestOverrun
                        ? `<p>
                            <strong>Highest recorded overrun:</strong>
                            ${escapeHTML(highestOverrun.id)} —
                            ${formatCurrency(highestOverrun.difference)}
                           </p>`
                        : `<p>
                            No shipment cost overruns detected in the current data.
                           </p>`
                }

                <p>
                    <strong>Shipments above estimate:</strong>
                    ${overruns.length}
                </p>

                <p>
                    <strong>Shipments below estimate:</strong>
                    ${savings.length}
                </p>

            </div>

            <small class="intelligence-note">
                These are automated rule-based insights,
                not machine-learning predictions.
            </small>

        </div>
    `;
}

// START DASHBOARD
document.addEventListener("DOMContentLoaded", loadDashboard);
