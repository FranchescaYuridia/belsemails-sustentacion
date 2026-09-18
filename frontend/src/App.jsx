import { Navigate, Route, Routes } from "react-router";
import TemplatesPage from "./pages/templates/TemplatesPage";
import CreateTemplatePage from "./pages/templates/CreateTemplatePage";

function App() {
  return(
  <Routes>
      <Route
        path="/templates"
        element={<TemplatesPage />}
      />

      <Route
        path="/templates/create"
        element={<CreateTemplatePage />}
      />

      <Route
      //Por ahora me mandara directo a las plantillas
        path="/"
        element={<Navigate to="/templates" replace />}
      />
    </Routes>
  );
}

export default App;