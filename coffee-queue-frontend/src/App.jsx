import { Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import CreateOrder from "./pages/CreateOrder";
import QueuePage from "./pages/QueuePage";
import BaristaPage from "./pages/BaristaPage";
import SimulationPage from "./pages/SimulationPage";

function App() {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<CreateOrder />} />
        <Route path="/queue" element={<QueuePage />} />
        <Route path="/baristas" element={<BaristaPage />} />
        <Route path="/simulate" element={<SimulationPage />} />
      </Routes>
    </>
  );
}

export default App;
