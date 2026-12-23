import { Link } from "react-router";

import Sidebar from "../../components/layout/Sidebar";
import CampaignList from "../../components/campaigns/CampaignList";
import AllowIf from "../../components/auth/AllowIf";
import "../../styles/TemplatesPage.css";

function CampaignsPage() {
  return (
    <div className="templates-page">
      <Sidebar />

      <main className="templates-content">
        <div className="templates-header">
          <h1 className="templates-title">
            Administración de campañas
          </h1>
        </div>

        <CampaignList />

      <AllowIf permission="CAMPAIGN_CREATE">
        <div className="create-template-container">
          <Link
            className="create-template-button"
            to="/campaigns/create"
          >
            + Crear nueva campaña
          </Link>
        </div>
      </AllowIf>
      </main>
    </div>
  );
}

export default CampaignsPage;