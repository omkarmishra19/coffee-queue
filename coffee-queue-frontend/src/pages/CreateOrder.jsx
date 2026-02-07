import { useState } from "react";

function CreateOrder() {
  const [customerName, setCustomerName] = useState("");
  const [drinkType, setDrinkType] = useState("");

  const handleSubmit = async () => {
    await fetch("http://localhost:8080/orders", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ customerName, drinkType })
    });

    setCustomerName("");
    setDrinkType("");
    alert("Order created!");
  };

  return (
    <div style={{ padding: "20px" }}>
      <h2>Create Order</h2>

      <input
        placeholder="Customer Name"
        value={customerName}
        onChange={(e) => setCustomerName(e.target.value)}
      />

      <br /><br />

      <input
        placeholder="Drink Type"
        value={drinkType}
        onChange={(e) => setDrinkType(e.target.value)}
      />

      <br /><br />

      <button onClick={handleSubmit}>Create Order</button>
    </div>
  );
}

export default CreateOrder;
