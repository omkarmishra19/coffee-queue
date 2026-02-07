import { useState } from "react";
import "../styles/table.css";

function SimulationPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const runSimulation = async () => {
    setLoading(true);
    setError("");
    try {
      const res = await fetch("http://localhost:8080/simulate", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({})
      });
      const json = await res.json();
      setData(json);
    } catch (err) {
      setError("Failed to run simulation");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <h2>Simulation (7:00 AM - 10:00 AM)</h2>
      <p>3 baristas, 10 minute wait time SLA, 10 test cases with 200-300 orders.</p>

      <button onClick={runSimulation} disabled={loading}>
        {loading ? "Running..." : "Run Simulation"}
      </button>

      {error && <p style={{ color: "red" }}>{error}</p>}

      {data && (
        <>
          <h3>Summary</h3>
          <table className="styled-table">
            <thead>
              <tr>
                <th>Total Orders</th>
                <th>Completed</th>
                <th>Completed By 10 AM</th>
                <th>Complaints</th>
                <th>Avg Wait (min)</th>
                <th>Avg Total (min)</th>
                <th>Max Wait (min)</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td>{data.summary.totalOrders}</td>
                <td>{data.summary.completedOrders}</td>
                <td>{data.summary.completedByWindow}</td>
                <td>{data.summary.complaints}</td>
                <td>{data.summary.avgWaitMinutes}</td>
                <td>{data.summary.avgTotalMinutes}</td>
                <td>{data.summary.maxWaitMinutes}</td>
              </tr>
            </tbody>
          </table>

          <h3>Test Cases</h3>
          <table className="styled-table">
            <thead>
              <tr>
                <th>Case</th>
                <th>Total Orders</th>
                <th>Completed</th>
                <th>Completed By 10 AM</th>
                <th>Complaints</th>
                <th>Avg Wait (min)</th>
                <th>Avg Total (min)</th>
                <th>Max Wait (min)</th>
              </tr>
            </thead>
            <tbody>
              {data.testCases.map((tc) => (
                <tr key={tc.id}>
                  <td>{tc.id}</td>
                  <td>{tc.totalOrders}</td>
                  <td>{tc.completedOrders}</td>
                  <td>{tc.completedByWindow}</td>
                  <td>{tc.complaints}</td>
                  <td>{tc.avgWaitMinutes}</td>
                  <td>{tc.avgTotalMinutes}</td>
                  <td>{tc.maxWaitMinutes}</td>
                </tr>
              ))}
            </tbody>
          </table>

          {data.testCases.map((tc) => (
            <div key={`orders-${tc.id}`} style={{ marginTop: "20px" }}>
              <h4>Orders - Test Case {tc.id}</h4>
              <table className="styled-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Drink</th>
                    <th>Prep (min)</th>
                    <th>Priority</th>
                    <th>Arrival (min)</th>
                    <th>Start (min)</th>
                    <th>End (min)</th>
                    <th>Wait (min)</th>
                    <th>Complaint</th>
                    <th>Done By 10 AM</th>
                  </tr>
                </thead>
                <tbody>
                  {tc.orders.map((o) => (
                    <tr key={`${tc.id}-${o.id}`}>
                      <td>{o.id}</td>
                      <td>{o.drinkType}</td>
                      <td>{o.prepTime}</td>
                      <td>{o.priorityScore}</td>
                      <td>{o.arrivalMinute}</td>
                      <td>{o.startMinute}</td>
                      <td>{o.endMinute}</td>
                      <td>{o.waitMinutes}</td>
                      <td>{o.complaint ? "YES" : "NO"}</td>
                      <td>{o.completedByWindow ? "YES" : "NO"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ))}
        </>
      )}
    </div>
  );
}

export default SimulationPage;
