import { useEffect, useState } from "react";
import { getVariables } from "../../services/variableService";
import "../../styles/TemplateEditor.css";
import PreviewCanvas from "./PreviewCanvas";

import {
  createBlock,
  parseHtmlToBlocks,
  generateHtml
} from "../../utils/templateEditorUtils";

const VARIABLE_LABELS = {
  CONTACT_NAME: "Nombre del contacto",
  COMPANY_NAME: "Nombre de la empresa",
  CONTACT_EMAIL: "Correo del contacto",
  COMMERCIAL_EMAIL: "Correo comercial",
  USER_NAME: "Nombre del usuario"
};

function TemplateEditor({
  initialHtml = "",
  onChange,
  contentError,
  variableError,
  campaignTitleError,
  campaignContentError
}) {
  const [blocks, setBlocks] = useState(() =>
    parseHtmlToBlocks(initialHtml)
  );
  const [variables, setVariables] = useState([]);
  const [variablesMessage, setVariablesMessage] = useState("");
  const [activeBlockId, setActiveBlockId] = useState(null);

  useEffect(() => {
    async function loadVariables() {
      try {
        const data = await getVariables();
        setVariables(data);
      } catch (error) {
        setVariablesMessage(error.message);
      }
    }

    loadVariables();
  }, []);


  function saveBlocks(newBlocks) {
    setBlocks(newBlocks);
    onChange(generateHtml(newBlocks));
  }

  function addBlock(type) {
    const isUniqueBlock =
      type === "campaignTitle" ||
      type === "campaignContent";

    const alreadyExists = blocks.some(
      (block) => block.type === type
    );

    if (isUniqueBlock && alreadyExists) {
      return;
    }

    saveBlocks([...blocks, createBlock(type)]);
  }

  function updateBlock(id, field, value) {
    const newBlocks = blocks.map((block) =>
      block.id === id
        ? { ...block, [field]: value }
        : block
    );

    saveBlocks(newBlocks);
  }

  function moveBlock(draggedId, targetId) {
  if (draggedId === targetId) {
    return;
  }

  const newBlocks = [...blocks];

  const draggedIndex = newBlocks.findIndex(
    (block) => block.id === draggedId
  );

  const targetIndex = newBlocks.findIndex(
    (block) => block.id === targetId
  );

  if (draggedIndex === -1 || targetIndex === -1) {
    return;
  }

  const [draggedBlock] = newBlocks.splice(draggedIndex, 1);

  newBlocks.splice(targetIndex, 0, draggedBlock);

  saveBlocks(newBlocks);
}

  function deleteBlock(id) {
    const newBlocks = blocks.filter(
      (block) => block.id !== id
    );

    saveBlocks(newBlocks);
  }


function dropVariableOnBlock(blockId, variableName) {
  const token = `{{${variableName}}}`;

  if (!blockId) {
    const newBlock = createBlock("text");
    newBlock.content = token;
    saveBlocks([...blocks, newBlock]);
    return;
  }

  const selectedBlock = blocks.find(
    (block) => block.id === blockId
  );

  if (!selectedBlock) {
    return;
  }

  const space = selectedBlock.content ? " " : "";

  updateBlock(
    blockId,
    "content",
    `${selectedBlock.content}${space}${token}`
  );
}

  function insertVariable(variableName) {
    const token = `{{${variableName}}}`;

    const selectedBlock = blocks.find(
      (block) => block.id === activeBlockId
    );

    if (
      selectedBlock &&
      (selectedBlock.type === "title" ||
        selectedBlock.type === "text")
    ) {
      updateBlock(
        selectedBlock.id,
        "content",
        `${selectedBlock.content}${
          selectedBlock.content ? " " : ""
        }${token}`
      );
      return;
    }

    const variableBlock = createBlock("text");
    variableBlock.content = token;

    saveBlocks([...blocks, variableBlock]);
    setActiveBlockId(variableBlock.id);
  }

  return (
    <div className="template-editor">
      <section className="editor-panel">
        <h2>Elementos</h2>

        <div className="editor-tools">

          <button
            className={campaignTitleError ? "tool-error" : ""}
            type="button"
            draggable={!blocks.some(
              (block) => block.type === "campaignTitle"
            )}
            disabled={blocks.some(
              (block) => block.type === "campaignTitle"
            )}
            onDragStart={(event) =>
              event.dataTransfer.setData(
                "blockType",
                "campaignTitle"
              )
            }
            onClick={() => addBlock("campaignTitle")}
          >
            + Título de campaña
          </button>

          <button
            className={campaignContentError ? "tool-error" : ""}
            type="button"
            draggable={!blocks.some(
              (block) => block.type === "campaignContent"
            )}
            disabled={blocks.some(
              (block) => block.type === "campaignContent"
            )}
            onDragStart={(event) =>
              event.dataTransfer.setData("blockType", "campaignContent")
            }
            onClick={() => addBlock("campaignContent")}
          >
           + Contenido de campaña
          </button>

          <button
            type="button"
            draggable
            onDragStart={(event) =>
              event.dataTransfer.setData("blockType", "title")
            }
            onClick={() => addBlock("title")}
          >
            + Título personalizado
          </button>

          <button
            type="button"
            draggable
            onDragStart={(event) =>
              event.dataTransfer.setData("blockType", "text")
            }
            onClick={() => addBlock("text")}
          >
            + Texto
          </button>

          <button
            type="button"
            draggable
            onDragStart={(event) =>
              event.dataTransfer.setData("blockType", "image")
            }
            onClick={() => addBlock("image")}
          >
            + Imagen
          </button>

          <button
            type="button"
            draggable
            onDragStart={(event) =>
              event.dataTransfer.setData("blockType", "button")
            }
            onClick={() => addBlock("button")}
          >
            + Botón
          </button>

          {campaignTitleError && (
            <p className="validation-message">
              {campaignTitleError}
            </p>
          )}

          {campaignContentError && (
            <p className="validation-message">
              {campaignContentError}
            </p>
          )}

        </div>
        
        <h2 className="variables-title">
          Datos personalizados
        </h2>

        <div
        className={`editor-variables ${
          variableError ? "section-error" : ""
        }`}
      >
        {variableError && (
          <p className="validation-message">
            {variableError}
          </p>
        )}

          {variables
              .filter(
                (variable) =>
                  variable.variableName !== "CAMPAIGN_CONTENT" &&
                  variable.variableName !== "CAMPAIGN_NAME"
              )
              .map((variable) => (
            <button
                key={variable.variableId}
                type="button"
                draggable
                onDragStart={(event) => {
                  event.dataTransfer.setData(
                    "variableName",
                    variable.variableName
                  );
                }}
                onClick={() => insertVariable(variable.variableName)}
              >
                {VARIABLE_LABELS[variable.variableName] ??
                  variable.variableName}
              </button>
          ))}
        </div>

        {variablesMessage && (
          <p className="variables-message">
            {variablesMessage}
          </p>
        )}
      </section>

      <section
        className={`preview-panel ${
          contentError ? "section-error" : ""
        }`}
      >
        {contentError && (
        <p className="validation-message">
          {contentError}
        </p>
      )}
        <h2>Vista previa</h2>

        <PreviewCanvas
          blocks={blocks}
          onAddBlock={addBlock}
          onUpdate={updateBlock}
          onDelete={deleteBlock}
          onDropVariable={dropVariableOnBlock}
          onMoveBlock={moveBlock}
          onFocusBlock={setActiveBlockId}
        />
      </section>
    </div>
  );
}

export default TemplateEditor;