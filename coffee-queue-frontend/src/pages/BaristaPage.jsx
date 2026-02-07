import { useEffect, useState } from "react";
import "../styles/table.css";
import "../styles/status.css";

function BaristaPage() {
  const [baristas, setBaristas] = useState([]);

  const fetchBaristas = async () => {
    try {
      const res = await fetch("http://localhost:8080/baristas");
      const data = await res.json();
      setBaristas(data);
    } catch (err) {
      console.error("Error fetching baristas", err);
    }
  };

  useEffect(() => {
    fetchBaristas();

    // auto refresh every 3 seconds
    const interval = setInterval(fetchBaristas, 3000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="page">
      <h2>☕ Barista Status</h2>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Status</th>
            <th>Current Order</th>
          </tr>
        </thead>
        <tbody>
          {baristas.map((b) => (
            <tr key={b.id}>
              <td>{b.id}</td>
              <td>{b.name}</td>

              {/* 🔥 STATUS COLOR LOGIC */}
              <td className={b.busy ? "status-busy" : "status-free"}>
                {b.busy ? "BUSY 🔴" : "FREE 🟢"}
              </td>

              <td>{b.currentOrderId ?? "-"}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default BaristaPage;
