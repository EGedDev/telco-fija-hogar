import { useEffect, useState } from "react";
import Login from "./pages/login";
import NuevaVenta from "./pages/NuevaVenta";
import Backoffice from "./pages/Backoffice";
import Supervisor from "./pages/Supervisor";
import Admin from "./pages/Admin";
import api from "./api/api";
import "./App.css";

interface Venta {
  id: number;
  agenteId: number;
  dniCliente: string;
  nombreCliente: string;
  telefonoCliente: string;
  direccionCliente: string;
  planActual: string;
  planNuevo: string;
  codigoLlamada: string;
  producto: string;
  monto: number;
  estado: string;
  motivoRechazo: string | null;
  fechaRegistro: string;
  fechaValidacion: string | null;
}

interface PageResponse {
  content: Venta[];
  totalElements: number;
}

function DashboardAgente() {
  const username = localStorage.getItem("username") ?? "";
  const rol = localStorage.getItem("rol") ?? "";

  const [ventas, setVentas] = useState<Venta[]>([]);
  const [total, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [mostrarNuevaVenta, setMostrarNuevaVenta] =
    useState(false);

  useEffect(() => {
    cargarVentas();
  }, []);

  const cargarVentas = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get<PageResponse>(
        "/ventas/mis-ventas?page=0&size=10&sortBy=fechaRegistro&direction=desc"
      );

      setVentas(response.data.content);
      setTotal(response.data.totalElements);
    } catch (error) {
      console.error(error);
      setError("No se pudieron cargar las ventas.");
    } finally {
      setLoading(false);
    }
  };

  const cerrarSesion = () => {
    localStorage.clear();
    window.location.reload();
  };

  const pendientes = ventas.filter(
    (venta) => venta.estado === "PENDIENTE"
  ).length;

  const aprobadas = ventas.filter(
    (venta) => venta.estado === "APROBADA"
  ).length;

  const rechazadas = ventas.filter(
    (venta) => venta.estado === "RECHAZADA"
  ).length;

  if (mostrarNuevaVenta) {
    return (
      <div className="app-container">
        <header className="topbar">
          <div>
            <h1>Telco Fija Hogar</h1>
            <span>Sistema de gestión de ventas</span>
          </div>

          <div className="user-info">
            <div>
              <strong>{username}</strong>
              <small>{rol}</small>
            </div>

            <button onClick={cerrarSesion}>
              Cerrar sesión
            </button>
          </div>
        </header>

        <main className="dashboard">
          <NuevaVenta
            onCancel={() =>
              setMostrarNuevaVenta(false)
            }
            onCreated={async () => {
              setMostrarNuevaVenta(false);
              await cargarVentas();
            }}
          />
        </main>
      </div>
    );
  }

  return (
    <div className="app-container">
      <header className="topbar">
        <div>
          <h1>Telco Fija Hogar</h1>
          <span>Sistema de gestión de ventas</span>
        </div>

        <div className="user-info">
          <div>
            <strong>{username}</strong>
            <small>{rol}</small>
          </div>

          <button onClick={cerrarSesion}>
            Cerrar sesión
          </button>
        </div>
      </header>

      <main className="dashboard">
        <h2>Dashboard</h2>

        <div className="stats-grid">
          <div className="stat-card">
            <span>Total ventas</span>
            <strong>{total}</strong>
          </div>

          <div className="stat-card">
            <span>Pendientes</span>
            <strong>{pendientes}</strong>
          </div>

          <div className="stat-card">
            <span>Aprobadas</span>
            <strong>{aprobadas}</strong>
          </div>

          <div className="stat-card">
            <span>Rechazadas</span>
            <strong>{rechazadas}</strong>
          </div>
        </div>

        <section className="card">
          <div className="section-header">
            <div>
              <h3>Mis ventas</h3>
              <p>
                Últimas ventas registradas por {username}
              </p>
            </div>

            <button
              className="primary-button"
              onClick={() =>
                setMostrarNuevaVenta(true)
              }
            >
              + Nueva venta
            </button>
          </div>

          {loading && <p>Cargando ventas...</p>}

          {error && (
            <div className="error-message">
              {error}
            </div>
          )}

          {!loading && !error && (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Plan nuevo</th>
                    <th>Monto</th>
                    <th>Estado</th>
                  </tr>
                </thead>

                <tbody>
                  {ventas.length === 0 ? (
                    <tr>
                      <td colSpan={6}>
                        No tienes ventas registradas.
                      </td>
                    </tr>
                  ) : (
                    ventas.map((venta) => (
                      <tr key={venta.id}>
                        <td>{venta.id}</td>
                        <td>{venta.nombreCliente}</td>
                        <td>{venta.producto}</td>
                        <td>{venta.planNuevo}</td>
                        <td>
                          S/ {venta.monto.toFixed(2)}
                        </td>
                        <td>
                          <span
                            className={`status status-${venta.estado.toLowerCase()}`}
                          >
                            {venta.estado}
                          </span>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}

function App() {
  const token = localStorage.getItem("token");
  const rol = localStorage.getItem("rol");

  if (!token) {
    return <Login />;
  }

  if (rol === "ADMIN") {
    return (
      <Admin
        onLogout={() => {
          localStorage.clear();
          window.location.reload();
        }}
      />
    );
  }

  if (rol === "BACKOFFICE") {
    return (
      <Backoffice
        onLogout={() => {
          localStorage.clear();
          window.location.reload();
        }}
      />
    );
  }

  if (rol === "SUPERVISOR") {
    return (
      <Supervisor
        onLogout={() => {
          localStorage.clear();
          window.location.reload();
        }}
      />
    );
  }

  return <DashboardAgente />;
}

export default App;