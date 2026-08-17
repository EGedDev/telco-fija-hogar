interface AdminProps {
  onLogout: () => void;
}

function Admin({ onLogout }: AdminProps) {
  const username = localStorage.getItem("username") ?? "";
  const rol = localStorage.getItem("rol") ?? "";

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

          <button onClick={onLogout}>
            Cerrar sesión
          </button>
        </div>
      </header>

      <main className="dashboard">
        <section className="card admin-card">
          <h2>Panel administrativo</h2>

          <p>
            Usuario autenticado correctamente como
            <strong> ADMIN</strong>.
          </p>

          <p>
            La prueba técnica no define operaciones
            funcionales específicas para este rol.
          </p>
        </section>
      </main>
    </div>
  );
}

export default Admin;