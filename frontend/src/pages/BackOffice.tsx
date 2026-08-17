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

interface PageResponse {
  content: Venta[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

interface BackofficeProps {
  onLogout: () => void;
}

function Backoffice({ onLogout }: BackofficeProps) {
  const username = localStorage.getItem("username") ?? "";
  const rol = localStorage.getItem("rol") ?? "";

  const [ventas, setVentas] = useState<Venta[]>([]);
  const [total, setTotal] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [procesandoId, setProcesandoId] = useState<number | null>(
    null
  );

  const [ventaRechazo, setVentaRechazo] = useState<number | null>(
    null
  );

  const [motivoRechazo, setMotivoRechazo] = useState("");

  useEffect(() => {
    cargarPendientes();
  }, []);

  const cargarPendientes = async () => {
    try {
      setLoading(true);
      setError("");

      const response = await api.get<PageResponse>(
        "/ventas/pendientes?page=0&size=50"
      );

      setVentas(response.data.content);
      setTotal(response.data.totalElements);
    } catch (error) {
      console.error(error);
      setError(
        "No se pudieron cargar las ventas pendientes."
      );
    } finally {
      setLoading(false);
    }
  };

  const aprobarVenta = async (id: number) => {
    const confirmar = window.confirm(
      "¿Está seguro de aprobar esta venta?"
    );

    if (!confirmar) {
      return;
    }

    try {
      setProcesandoId(id);
      setError("");

      await api.post(`/ventas/${id}/aprobar`);

      await cargarPendientes();
    } catch (error: any) {
      console.error(error);

      if (error.response?.data?.message) {
        setError(error.response.data.message);
      } else {
        setError("No se pudo aprobar la venta.");
      }
    } finally {
      setProcesandoId(null);
    }
  };

  const abrirRechazo = (id: number) => {
    setVentaRechazo(id);
    setMotivoRechazo("");
    setError("");
  };

  const cancelarRechazo = () => {
    setVentaRechazo(null);
    setMotivoRechazo("");
  };

  const rechazarVenta = async () => {
    if (ventaRechazo === null) {
      return;
    }

    if (!motivoRechazo.trim()) {
      setError(
        "Debe ingresar un motivo para rechazar la venta."
      );
      return;
    }

    try {
      setProcesandoId(ventaRechazo);
      setError("");

      await api.post(
        `/ventas/${ventaRechazo}/rechazar`,
        {
          motivoRechazo: motivoRechazo.trim(),
        }
      );

      setVentaRechazo(null);
      setMotivoRechazo("");

      await cargarPendientes();
    } catch (error: any) {
      console.error(error);

      if (error.response?.data?.message) {
        setError(error.response.data.message);
      } else {
        setError("No se pudo rechazar la venta.");
      }
    } finally {
      setProcesandoId(null);
    }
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

        <h2>Backoffice</h2>

        <div className="stats-grid">

          <div className="stat-card">
            <span>Ventas pendientes</span>
            <strong>{total}</strong>
          </div>

          <div className="stat-card">
            <span>Estado</span>
            <strong>PENDIENTES</strong>
          </div>

        </div>

        <section className="card">

          <div className="section-header">
            <div>
              <h3>Ventas pendientes</h3>

              <p>
                Ventas que requieren validación del backoffice.
              </p>
            </div>

            <button
              className="primary-button"
              onClick={cargarPendientes}
              disabled={loading}
            >
              Actualizar
            </button>
          </div>

          {loading && (
            <p>Cargando ventas pendientes...</p>
          )}

          {error && (
            <div className="error-message">
              {error}
            </div>
          )}

          {!loading && !error && ventas.length === 0 && (
            <div className="empty-message">
              No hay ventas pendientes.
            </div>
          )}

          {!loading && ventas.length > 0 && (
            <div className="table-wrapper">

              <table>

                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>DNI</th>
                    <th>Teléfono</th>
                    <th>Plan actual</th>
                    <th>Plan nuevo</th>
                    <th>Código llamada</th>
                    <th>Monto</th>
                    <th>Fecha</th>
                    <th>Acciones</th>
                  </tr>
                </thead>

                <tbody>

                  {ventas.map((venta) => (

                    <tr key={venta.id}>

                      <td>
                        {venta.id}
                      </td>

                      <td>
                        <strong>
                          {venta.nombreCliente}
                        </strong>
                      </td>

                      <td>
                        {venta.dniCliente}
                      </td>

                      <td>
                        {venta.telefonoCliente}
                      </td>

                      <td>
                        {venta.planActual}
                      </td>

                      <td>
                        {venta.planNuevo}
                      </td>

                      <td>
                        {venta.codigoLlamada}
                      </td>

                      <td>
                        S/ {venta.monto.toFixed(2)}
                      </td>

                      <td>
                        {new Date(
                          venta.fechaRegistro
                        ).toLocaleDateString("es-PE")}
                      </td>

                      <td>

                        <div className="action-buttons">

                          <button
                            className="approve-button"
                            onClick={() =>
                              aprobarVenta(venta.id)
                            }
                            disabled={
                              procesandoId === venta.id
                            }
                          >
                            {procesandoId === venta.id
                              ? "Procesando..."
                              : "Aprobar"}
                          </button>

                          <button
                            className="reject-button"
                            onClick={() =>
                              abrirRechazo(venta.id)
                            }
                            disabled={
                              procesandoId === venta.id
                            }
                          >
                            Rechazar
                          </button>

                        </div>

                      </td>

                    </tr>

                  ))}

                </tbody>

              </table>

            </div>
          )}

        </section>

        {ventaRechazo !== null && (

          <div className="modal-overlay">

            <div className="modal">

              <h3>Rechazar venta #{ventaRechazo}</h3>

              <p>
                Indique el motivo por el cual se rechaza
                esta venta.
              </p>

              <textarea
                value={motivoRechazo}
                onChange={(event) =>
                  setMotivoRechazo(event.target.value)
                }
                placeholder="Ej. Los datos del cliente no coinciden..."
                rows={5}
              />

              <div className="modal-actions">

                <button
                  onClick={cancelarRechazo}
                  disabled={procesandoId !== null}
                >
                  Cancelar
                </button>

                <button
                  className="reject-button"
                  onClick={rechazarVenta}
                  disabled={procesandoId !== null}
                >
                  {procesandoId !== null
                    ? "Rechazando..."
                    : "Confirmar rechazo"}
                </button>

              </div>

            </div>

          </div>

        )}

      </main>

    </div>
  );
}

export default Backoffice;