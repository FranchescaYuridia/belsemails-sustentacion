import { useState } from "react";
import { Link } from "react-router";

import ConfirmModal from "../common/ConfirmModal";
import { useAsyncData } from "../../hooks/useAsyncData";
import {
  getCampaigns,
  deleteCampaign
} from "../../services/campaignService";

import "../../styles/TemplateList.css";
import { fillPreviewPlaceholders } from "../../utils/campaignPreview";
import SearchBar from "../common/SearchBar";
import AllowIf from "../auth/AllowIf";


function buildCampaignPreview(campaign) {
  if (!campaign.campaignStructure?.trim()) {
    return "";
  }

  const documentHtml = new DOMParser().parseFromString(
    campaign.campaignStructure,
    "text/html"
  );

  const blockElements = [
    ...documentHtml.querySelectorAll("[data-block-type]")
  ];

  const templateContent =
    blockElements.length > 0
      ? blockElements
          .map((element) => element.outerHTML)
          .join("")
      : campaign.campaignStructure;

  const content = fillPreviewPlaceholders(templateContent, {
    campaignName: campaign.campaignName,
    campaignContent: campaign.campaignContent
  });

  return `
    <!DOCTYPE html>
    <html lang="es">
      <head>
        <style>
          * {
            box-sizing: border-box;
          }

          html,
          body {
            min-height: 100%;
            margin: 0;
          }

          body {
            padding: 18px;
            overflow: hidden;
            background-color: #eeeeee;
            font-family: Arial, sans-serif;
          }

          .preview-paper {
            min-height: 600px;
            padding: 24px;
            border-radius: 6px;
            background-color: white;
            color: #333333;
            font-size: 15px;
            line-height: 1.5;
          }

          .preview-paper,
          .preview-paper * {
            max-width: 100% !important;
            box-sizing: border-box;
            overflow-wrap: anywhere;
            word-break: break-word;
          }

          .preview-paper h1 {
            font-size: 22px !important;
          }

          .preview-paper p {
            font-size: 15px !important;
          }
        </style>
      </head>

      <body>
        <main class="preview-paper">
          ${content}
        </main>
      </body>
    </html>
  `;
}

function CampaignList() {
  const { data, error, loading, reload } = useAsyncData(getCampaigns);
  const campaigns = data ?? [];

  // Aviso de acciones (por ejemplo, "Campaña eliminada"). Los errores de carga vienen de "error".
  const [actionMessage, setActionMessage] = useState("");
  const [campaignToDelete, setCampaignToDelete] =
    useState(null);
  const [search, setSearch] = useState("");

  const message =
    actionMessage || error || (loading ? "Cargando campañas..." : "");

  function handleDelete(campaign) {
    setCampaignToDelete(campaign);
  }

  async function confirmDelete() {
    if (!campaignToDelete) {
      return;
    }

    try {
      await deleteCampaign(campaignToDelete.campaignId);
      setCampaignToDelete(null);
      reload();
      setActionMessage("Campaña eliminada correctamente");
    } catch (deleteError) {
      setCampaignToDelete(null);
      setActionMessage(deleteError.message);
    }
  }

  const filteredCampaigns = campaigns.filter((campaign) => {
    const searchText = search.trim().toLowerCase();

    return (
      campaign.campaignName
        .toLowerCase()
        .includes(searchText) ||
      campaign.subject
        .toLowerCase()
        .includes(searchText) ||
      campaign.templateName
        .toLowerCase()
        .includes(searchText)
    );
  });

  return (
    <section className="template-list-section">
      {message && (
        <p className="template-message">{message}</p>
      )}

      <div className="list-toolbar">
        <SearchBar
          value={search}
          onChange={setSearch}
          placeholder="Buscar campaña..."
        />
      </div>

      {campaigns.length === 0 && !message && (
        <p>No existen campañas registradas.</p>
      )}

      {filteredCampaigns.length === 0 &&
        campaigns.length > 0 && (
          <p className="template-message">
            No se encontraron campañas.
          </p>
        )}

      <div className="template-grid">
        {filteredCampaigns.map((campaign) => (
          <article
            className="template-card"
            key={campaign.campaignId}
          >
            <h2>{campaign.campaignName}</h2>
            <p className="template-description">
              {campaign.subject}
            </p>

            <div className="template-preview">
              {campaign.campaignStructure?.trim() ? (
                <iframe
                  className="template-preview-frame"
                  title={`Vista previa de ${campaign.campaignName}`}
                  srcDoc={buildCampaignPreview(campaign)}
                  sandbox=""
                  loading="lazy"
                  tabIndex="-1"
                />
              ) : (
                <p className="template-preview-empty">
                  Esta campaña no tiene estructura
                </p>
              )}
            </div>

            <p className="template-description">
              <strong>Asunto:</strong> {campaign.subject}
            </p>

            <p className="template-description">
              Plantilla: {campaign.templateName}
            </p>

          
            <div className="template-actions">
              <AllowIf permission="CAMPAIGN_UPDATE">
              <Link
                className="edit-button"
                to={`/campaigns/${campaign.campaignId}/edit`}
              >
                ✎ Editar
              </Link>
              </AllowIf>


              <AllowIf permission="CAMPAIGN_DELETE">
              <button
                className="delete-button"
                type="button"
                onClick={() => handleDelete(campaign)}
              >
                🗑 Eliminar
              </button>
              </AllowIf>
            </div>
          </article>
        ))}
      </div>

      <ConfirmModal
        isOpen={Boolean(campaignToDelete)}
        message={`¿Estás segura de que deseas eliminar “${campaignToDelete?.campaignName}”?`}
        onCancel={() => setCampaignToDelete(null)}
        onConfirm={confirmDelete}
      />
    </section>
  );
}

export default CampaignList;