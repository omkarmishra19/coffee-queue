import { Link } from "react-router-dom";
import "../styles/main.css";

function Navbar() {
  return (
    <nav className="navbar">
      <Link to="/">Create Order</Link>
      <Link to="/queue">Live Queue</Link>
      <Link to="/baristas">Baristas</Link>
      <Link to="/simulate">Simulation</Link>
    </nav>
  );
}

export default Navbar;
