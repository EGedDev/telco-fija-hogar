import { useEffect, useState } from "react";
import api from "../api/api";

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

interface VentaPorDia {
  fecha: string;
  count: number;
  monto: number;
}

interface ReporteResumen {
  pendientes: number;
  aprobadas: number;
  rechazadas: number;
  montoTotalAprobadas: number;
  ventasPorDia: VentaPorDia[];
}

interface SupervisorProps {
  onLogout: () => void;
}

function Supervisor({ onLogout }: SupervisorProps) {
  const username = localStorage.getItem("username") ?? "";
  const rol = localStorage.getItem("rol") ?? "";

  const [ventas, setVentas] = useState<Venta[]>([]);
  const [reporte, setReporte] = useState<ReporteResumen | null>(null);

  const [estado, setEstado] = useState("");
  const [agenteId, setAgenteId] = useState("");
  const [desde, setDesde] = useState("");
  const [hasta, setHasta] = useState("");

  const [periodo, setPeriodo] = useState<"DIA" | "MES" | "RANGO">(
    "MES"
  );
  const [fechaPeriodo, setFechaPeriodo] = useState(
    new Date().toISOString().slice(0, 10)
  );

  const [loadingVentas, setLoadingVentas] = useState(true);
  const [loadingReporte, setLoadingReporte] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    cargarVentas();
    cargarReporte();
  }, []);

  const cargarVentas = async () => {
    try {
      setLoadingVentas(true);
      setError("");

      const params = new URLSearchParams();

      if (estado) {
        params.append("estado", estado);
      }

      if (agenteId) {
        params.append("agenteId", agenteId);
      }

      if (desde) {
        params.append("desde", `${desde}T00:00:00`);
      }

      if (hasta) {
        params.append("hasta", `${hasta}T23:59:59`);
      }

      const query = params.toString();

      const response = await api.get<Venta[]>(
        `/ventas/equipo${query ? `?${query}` : ""}`
      );

      setVentas(response.data);
    } catch (error: any) {
      console.error(error);

      if (error.response?.data?.message) {
        setError(error.response.data.message);
      } else {
        setError("No se pudieron cargar las ventas del equipo.");
      }
    } finally {
      setLoadingVentas(false);
    }
  };

  const cargarReporte = async () => {
    try {
      setLoadingReporte(true);
      setError("");

      let endpoint = "/reportes/resumen";

      if (periodo === "DIA") {
        endpoint += `?periodo=DIA&fecha=${fechaPeriodo}`;
      }

      if (periodo === "MES") {
        endpoint += `?periodo=MES&fecha=${fechaPeriodo}`;
      }

      if (periodo === "RANGO" && desde && hasta) {
        endpoint +=
          `?desde=${desde}T00:00:00` +
          `&hasta=${hasta}T23:59:59`;
      }

      const response =
        await api.get<ReporteResumen>(endpoint);

      setReporte(response.data);
    } catch (error: any) {
      console.error(error);

      if (error.response?.data?.message) {
        setError(error.response.data.message);
      } else {
        setError("No se pudo cargar el reporte.");
      }
    } finally {
      setLoadingReporte(false);
    }
  };

  const aplicarFiltros = async () => {
    await cargarVentas();
  };

  const actualizarReporte = async () => {
    await cargarReporte();
  };

  const cerrarSesion = () => {
    localStorage.clear();
    onLogout();
  };

  return (
    <div className="app-container">
      <header className="topbar">
        <div>
          <h1>Telco Fija Hogar</h1>
          <span>Panel de supervisor</span>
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
        <h2>Supervisor</h2>

        <div className="stats-grid">
          <div className="stat-card">
            <span>Pendientes</span>
            <strong>{reporte?.pendientes ?? 0}</strong>
          </div>

          <div className="stat-card">
            <span>Aprobadas</span>
            <strong>{reporte?.aprobadas ?? 0}</strong>
          </div>

          <div className="stat-card">
            <span>Rechazadas</span>
            <strong>{reporte?.rechazadas ?? 0}</strong>
          </div>

          <div className="stat-card">
            <span>Monto aprobado</span>
            <strong>
              S/ {(reporte?.montoTotalAprobadas ?? 0).toFixed(2)}
            </strong>
          </div>
        </div>

        <section className="card">
          <div className="section-header">
            <div>
              <h3>Ventas del equipo</h3>
              <p>
                Ventas registradas por los agentes bajo su
                supervisión.
              </p>
            </div>
          </div>

          <div className="filters-grid">
            <div className="form-group">
              <label>Estado</label>
              <select
                value={estado}
                onChange={(e) =>
                  setEstado(e.target.value)
                }
              >
                <option value="">Todos</option>
                <option value="PENDIENTE">
                  PENDIENTE
                </option>
                <option value="APROBADA">
                  APROBADA
                </option>
                <option value="RECHAZADA">
                  RECHAZADA
                </option>
              </select>
            </div>

            <div className="form-group">
              <label>Agente ID</label>
              <input
                type="number"
                value={agenteId}
                onChange={(e) =>
                  setAgenteId(e.target.value)
                }
                placeholder="Ej. 4"
              />
            </div>

            <div className="form-group">
              <label>Desde</label>
              <input
                type="date"
                value={desde}
                onChange={(e) =>
                  setDesde(e.target.value)
                }
              />
            </div>

            <div className="form-group">
              <label>Hasta</label>
              <input
                type="date"
                value={hasta}
                onChange={(e) =>
                  setHasta(e.target.value)
                }
              />
            </div>
          </div>

          <div className="form-actions">
            <button
              className="primary-button"
              onClick={aplicarFiltros}
            >
              Aplicar filtros
            </button>

            <button
              onClick={() => {
                setEstado("");
                setAgenteId("");
                setDesde("");
                setHasta("");
                cargarVentas();
              }}
            >
              Limpiar
            </button>
          </div>

          {loadingVentas && (
            <p>Cargando ventas...</p>
          )}

          {!loadingVentas && !error && (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Agente</th>
                    <th>Cliente</th>
                    <th>Plan nuevo</th>
                    <th>Monto</th>
                    <th>Estado</th>
                    <th>Fecha</th>
                  </tr>
                </thead>

                <tbody>
                  {ventas.length === 0 ? (
                    <tr>
                      <td colSpan={7}>
                        No se encontraron ventas.
                      </td>
                    </tr>
                  ) : (
                    ventas.map((venta) => (
                      <tr key={venta.id}>
                        <td>{venta.id}</td>
                        <td>{venta.agenteId}</td>
                        <td>{venta.nombreCliente}</td>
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
                        <td>
                          {new Date(
                            venta.fechaRegistro
                          ).toLocaleDateString("es-PE")}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="card">
          <div className="section-header">
            <div>
              <h3>Reporte resumen</h3>
              <p>
                Conteos, monto aprobado y ventas por día.
              </p>
            </div>
          </div>

          <div className="filters-grid">
            <div className="form-group">
              <label>Período</label>

              <select
                value={periodo}
                onChange={(e) =>
                  setPeriodo(
                    e.target.value as
                      | "DIA"
                      | "MES"
                      | "RANGO"
                  )
                }
              >
                <option value="DIA">Día</option>
                <option value="MES">Mes</option>
                <option value="RANGO">Rango</option>
              </select>
            </div>

            {periodo !== "RANGO" && (
              <div className="form-group">
                <label>Fecha</label>

                <input
                  type="date"
                  value={fechaPeriodo}
                  onChange={(e) =>
                    setFechaPeriodo(e.target.value)
                  }
                />
              </div>
            )}
          </div>

          {periodo === "RANGO" && (
            <div className="filters-grid">
              <div className="form-group">
                <label>Desde</label>

                <input
                  type="date"
                  value={desde}
                  onChange={(e) =>
                    setDesde(e.target.value)
                  }
                />
              </div>

              <div className="form-group">
                <label>Hasta</label>

                <input
                  type="date"
                  value={hasta}
                  onChange={(e) =>
                    setHasta(e.target.value)
                  }
                />
              </div>
            </div>
          )}

          <div className="form-actions">
            <button
              className="primary-button"
              onClick={actualizarReporte}
            >
              Actualizar reporte
            </button>
          </div>

          {loadingReporte && (
            <p>Cargando reporte...</p>
          )}

          {!loadingReporte && reporte && (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Fecha</th>
                    <th>Cantidad</th>
                    <th>Monto</th>
                  </tr>
                </thead>

                <tbody>
                  {reporte.ventasPorDia.length === 0 ? (
                    <tr>
                      <td colSpan={3}>
                        No hay ventas en el período.
                      </td>
                    </tr>
                  ) : (
                    reporte.ventasPorDia.map((item) => (
                      <tr key={item.fecha}>
                        <td>{item.fecha}</td>
                        <td>{item.count}</td>
                        <td>
                          S/ {item.monto.toFixed(2)}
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

export default Supervisor;