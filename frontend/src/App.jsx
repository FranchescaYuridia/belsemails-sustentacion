import { Navigate, Route, Routes } from "react-router";
import TemplatesPage from "./pages/templates/TemplatesPage";
import CreateTemplatePage from "./pages/templates/CreateTemplatePage";
import EditTemplatePage from "./pages/templates/EditTemplatePage";
import CampaignsPage from "./pages/campaigns/CampaignsPage";
import CreateCampaignPage from "./pages/campaigns/CreateCampaignPage";
import EditCampaignPage from "./pages/campaigns/EditCampaignPage";
import CompaniesPage from "./pages/clients/CompaniesPage";
import ContactsPage from "./pages/clients/ContactsPage";
import TagsPage from "./pages/clients/TagsPage";
import RecipientsPage from "./pages/clients/RecipientsPage";
import MailingsPage from "./pages/mailings/MailingsPage";
import MailingDetailPage from "./pages/mailings/MailingDetailPage";
import PortfolioPage from "./pages/clients/PortfolioPage";
import HomePage from "./pages/home/HomePage";
import UsersPage from "./pages/home/UsersPage";
import AuthProvider from "./context/AuthProvider";
import LoginPage from "./pages/auth/LoginPage";
import RequireAuth from "./components/auth/RequireAuth";
import RequirePermission from "./components/auth/RequirePermission";
import AppLayout from "./components/layout/AppLayout";

function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<LoginPage />} />

        <Route element={<RequireAuth />}>
          <Route element={<AppLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route
              path="/users"
              element={
                <RequirePermission permission="ROLE_SISTEMAS">
                  <UsersPage />
                </RequirePermission>
              }
            />
          </Route>
          <Route path="/portfolio" element={<RequirePermission permission="CLIENT_PORTFOLIO_READ"><AppLayout /></RequirePermission>}>
            <Route index element={<PortfolioPage />} />
          </Route>

          <Route path="/templates" element={<RequirePermission permission="TEMPLATE_READ"><TemplatesPage /></RequirePermission>} />
          <Route
            path="/templates/create"
            element={
              <RequirePermission permission="TEMPLATE_CREATE">
                <CreateTemplatePage />
              </RequirePermission>
            }
          />
          <Route
            path="/templates/:id/edit"
            element={
              <RequirePermission permission="TEMPLATE_UPDATE">
                <EditTemplatePage />
              </RequirePermission>
            }
          />

          <Route path="/campaigns" element={<RequirePermission permission="CAMPAIGN_READ"><CampaignsPage /></RequirePermission>} />
          <Route
            path="/campaigns/create"
            element={
              <RequirePermission permission="CAMPAIGN_CREATE">
                <CreateCampaignPage />
              </RequirePermission>
            }
          />
          <Route
            path="/campaigns/:id/edit"
            element={
              <RequirePermission permission="CAMPAIGN_UPDATE">
                <EditCampaignPage />
              </RequirePermission>
            }
          />

          <Route
            path="/clients"
            element={
              <RequirePermission permission="CLIENT_READ">
                <AppLayout />
              </RequirePermission>
            }
          >
            <Route index element={<CompaniesPage />} />
            <Route path="contacts" element={<ContactsPage />} />
            <Route path="tags" element={<TagsPage />} />
            <Route path="recipients" element={<Navigate to="/mailings/new" replace />} />
          </Route>

          <Route path="/mailings" element={<RequirePermission permission="MAILING_READ"><AppLayout /></RequirePermission>}>
            <Route index element={<MailingsPage />} />
            <Route path="new" element={<RecipientsPage />} />
            <Route path=":jobId" element={<MailingDetailPage />} />
          </Route>

          {/* Cualquier otra direccion vuelve al inicio */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Routes>
    </AuthProvider>
  );
}

export default App;
