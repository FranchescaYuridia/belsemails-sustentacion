import { useNavigate } from "react-router";

import CampaignForm from "../../components/campaigns/CampaignForm";
import { createCampaign } from "../../services/campaignService";

function CreateCampaignPage() {
  const navigate = useNavigate();

  async function handleCreate(campaignRequest) {
    await createCampaign(campaignRequest);
    navigate("/campaigns");
  }

  return (
    <main className="campaign-page">
      <h1 className="campaign-page-title">
        Crear campaña
      </h1>

      <CampaignForm
        onSubmit={handleCreate}
        submitLabel="Crear campaña"
      />
    </main>
  );
}

export default CreateCampaignPage;