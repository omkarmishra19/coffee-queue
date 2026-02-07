import { useEffect, useState } from "react";
import "../styles/table.css";
import "../styles/status.css";

function QueuePage() {
  const [orders, setOrders] = useState([]);

  const fetchQueue = async () => {
    try {
      const res = await fetch("http://localhost:8080/orders/queue");
      const data = await res.json();
      setOrders(data);
    } catch (err) {
      console.error("❌ Error fetching queue", err);
    }
  };

  // Auto refresh every 3 seconds
  useEffect(() => {
    fetchQueue(); // first load

    const interval = setInterval(fetchQueue, 3000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="page">
      <h2>📋 Live Order Queue</h2>

      {orders.length === 0 ? (
        <p>No orders in queue</p>
      ) : (
        <table className="styled-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Customer</th>
              <th>Drink</th>
              <th>Priority</th>
              <th>Status</th>
            </tr>
          </thead>

          <tbody>
            {orders.map((order) => (
              <tr key={order.id}>
                <td>{order.id}</td>
                <td>{order.customerName}</td>
                <td>{order.drinkType}</td>
                <td>{order.priorityScore}</td>
                <td>
                  <span className={`status ${order.status.toLowerCase()}`}>
                    {order.status}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

export default QueuePage;
