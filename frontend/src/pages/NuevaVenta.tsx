import { ChangeEvent, FormEvent, useState } from "react";
import api from "../api/api";

interface NuevaVentaProps {
  onCreated: () => void;
  onCancel: () => void;
}

function NuevaVenta({
  onCreated,
  onCancel,
}: NuevaVentaProps) {
  const [form, setForm] = useState({
    dniCliente: "",
    nombreCliente: "",
    telefonoCliente: "",
    direccionCliente: "",
    planActual: "",
    planNuevo: "",
    codigoLlamada: "",
    producto: "FIJA_HOGAR",
    monto: "",
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleChange = (
    event: ChangeEvent<HTMLInputElement | HTMLSelectElement>
  ) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const handleSubmit = async (
    event: FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault();

    setLoading(true);
    setError("");
    setSuccess("");

    try {
      await api.post("/ventas", {
        dniCliente: form.dniCliente,
        nombreCliente: form.nombreCliente,
        telefonoCliente: form.telefonoCliente,
        direccionCliente: form.direccionCliente,
        planActual: form.planActual,
        planNuevo: form.planNuevo,
        codigoLlamada: form.codigoLlamada,
        producto: form.producto,
        monto: Number(form.monto),
      });

      setSuccess("Venta registrada correctamente.");

      setTimeout(() => {
        onCreated();
      }, 500);
    } catch (error: any) {
      console.error("Error al registrar venta:", error);

      if (error.response?.data?.message) {
        setError(error.response.data.message);
      } else if (error.response?.data?.error) {
        setError(error.response.data.error);
      } else {
        setError(
          "No se pudo registrar la venta. Verifica los datos."
        );
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="card nueva-venta-card">
      <div className="section-header">
        <div>
          <h2>Nueva venta</h2>
          <p>
            Registra los datos de la venta del cliente.
          </p>
        </div>

        <button
          type="button"
          onClick={onCancel}
          disabled={loading}
        >
          Volver
        </button>
      </div>

      <form
        className="nueva-venta-form"
        onSubmit={handleSubmit}
      >
        <div className="form-grid">

          <div className="form-group">
            <label htmlFor="dniCliente">
              DNI del cliente
            </label>

            <input
              id="dniCliente"
              name="dniCliente"
              type="text"
              value={form.dniCliente}
              onChange={handleChange}
              placeholder="Ej. 12345678"
              maxLength={20}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="nombreCliente">
              Nombre del cliente
            </label>

            <input
              id="nombreCliente"
              name="nombreCliente"
              type="text"
              value={form.nombreCliente}
              onChange={handleChange}
              placeholder="Ej. Juan Perez"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="telefonoCliente">
              Teléfono
            </label>

            <input
              id="telefonoCliente"
              name="telefonoCliente"
              type="text"
              value={form.telefonoCliente}
              onChange={handleChange}
              placeholder="Ej. 987654321"
              maxLength={20}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="direccionCliente">
              Dirección
            </label>

            <input
              id="direccionCliente"
              name="direccionCliente"
              type="text"
              value={form.direccionCliente}
              onChange={handleChange}
              placeholder="Ej. Av. Lima 123"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="planActual">
              Plan actual
            </label>

            <select
              id="planActual"
              name="planActual"
              value={form.planActual}
              onChange={handleChange}
              required
            >
              <option value="">
                Seleccionar plan
              </option>

              <option value="Plan Básico">
                Plan Básico
              </option>

              <option value="Plan Fibra 300">
                Plan Fibra 300
              </option>

              <option value="Plan Fibra 600">
                Plan Fibra 600
              </option>

              <option value="Plan Fibra 800">
                Plan Fibra 800
              </option>
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="planNuevo">
              Plan nuevo
            </label>

            <select
              id="planNuevo"
              name="planNuevo"
              value={form.planNuevo}
              onChange={handleChange}
              required
            >
              <option value="">
                Seleccionar plan
              </option>

              <option value="Plan Básico">
                Plan Básico
              </option>

              <option value="Plan Fibra 300">
                Plan Fibra 300
              </option>

              <option value="Plan Fibra 600">
                Plan Fibra 600
              </option>

              <option value="Plan Fibra 800">
                Plan Fibra 800
              </option>
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="codigoLlamada">
              Código de llamada
            </label>

            <input
              id="codigoLlamada"
              name="codigoLlamada"
              type="text"
              value={form.codigoLlamada}
              onChange={handleChange}
              placeholder="Ej. CALL-0009"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="producto">
              Producto
            </label>

            <select
              id="producto"
              name="producto"
              value={form.producto}
              onChange={handleChange}
              required
            >
              <option value="FIJA_HOGAR">
                FIJA_HOGAR
              </option>
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="monto">
              Monto mensual
            </label>

            <input
              id="monto"
              name="monto"
              type="number"
              min="0"
              step="0.01"
              value={form.monto}
              onChange={handleChange}
              placeholder="Ej. 99.90"
              required
            />
          </div>

        </div>

        {error && (
          <div className="error-message">
            {error}
          </div>
        )}

        {success && (
          <div className="success-message">
            {success}
          </div>
        )}

        <div className="form-actions">
          <button
            type="button"
            onClick={onCancel}
            disabled={loading}
          >
            Cancelar
          </button>

          <button
            type="submit"
            className="primary-button"
            disabled={loading}
          >
            {loading
              ? "Registrando..."
              : "Registrar venta"}
          </button>
        </div>
      </form>
    </section>
  );
}

export default NuevaVenta;