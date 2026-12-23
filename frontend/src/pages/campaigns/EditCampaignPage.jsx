import { useEffect, useState } from "react";
import {
  useNavigate,
  useParams
} from "react-router";

import CampaignForm from "../../components/campaigns/CampaignForm";
import {
  getCampaignById,
  updateCampaign
} from "../../services/campaignService";

function EditCampaignPage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [campaign, setCampaign] = useState(null);
  const [message, setMessage] = useState(
    "Cargando campaña..."
  );

  useEffect(() => {
    async function loadCampaign() {
      try {
        const data = await getCampaignById(id);
        setCampaign(data);
        setMessage("");
      } catch (error) {
        setMessage(error.message);
      }
    }

    loadCampaign();
  }, [id]);

  async function handleUpdate(campaignRequest) {
    await updateCampaign(id, campaignRequest);
    navigate("/campaigns");
  }

  if (!campaign) {
    return (
      <main>
        <p>{message}</p>
      </main>
    );
  }

  return (
    <main className="campaign-page">
        <h1 className="campaign-page-title">
            Editar campaña
        </h1>

      <CampaignForm
        initialData={campaign}
        onSubmit={handleUpdate}
        submitLabel="Guardar cambios"
      />
    </main>
  );
}

export default EditCampaignPage;