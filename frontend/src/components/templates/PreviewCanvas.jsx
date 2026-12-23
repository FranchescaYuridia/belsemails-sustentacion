function PreviewCanvas({
  blocks,
  onAddBlock,
  onUpdate,
  onDelete,
  onDropVariable,
  onMoveBlock,
  onFocusBlock
}) {
  function handleCanvasDrop(event) {
    event.preventDefault();

    const blockType =
      event.dataTransfer.getData("blockType");

    const variableName =
      event.dataTransfer.getData("variableName");

    if (blockType) {
      onAddBlock(blockType);
    } else if (variableName) {
      onDropVariable(null, variableName);
    }
  }

    function handleVariableDrop(event, block) {
    const variableName =
        event.dataTransfer.getData("variableName");

    if (!variableName) {
        return;
    }

    event.preventDefault();
    event.stopPropagation();

    if (
        block.type === "title" ||
        block.type === "text"
    ) {
        onDropVariable(block.id, variableName);
    }
    }


    function handleBlockDrop(event, targetBlock) {
        const draggedId =
            event.dataTransfer.getData("blockId");

        if (draggedId) {
            event.preventDefault();
            event.stopPropagation();

            onMoveBlock(draggedId, targetBlock.id);
            return;
        }

        handleVariableDrop(event, targetBlock);
    }

  return (
    <div
      className="preview-canvas"
      onDragOver={(event) => event.preventDefault()}
      onDrop={handleCanvasDrop}
    >
      {blocks.length === 0 && (
        <p className="canvas-empty">
          Arrastra un elemento aquí para comenzar
        </p>
      )}

      {blocks.map((block) => (
        <div
          className="canvas-block"
          key={block.id}
          onDragOver={(event) => event.preventDefault()}
          onDrop={(event) =>
            handleBlockDrop(event, block)
            }
        >
        <span
            className="canvas-drag-handle"
            draggable
            title="Arrastrar para mover"
            onDragStart={(event) => {
                event.stopPropagation();
                event.dataTransfer.setData(
                "blockId",
                block.id
                );
            }}
            >
            ⠿
        </span>

          <button
            className="canvas-delete"
            type="button"
            onClick={() => onDelete(block.id)}
          >
            ×
          </button>

          {block.type === "title" && (
            <input
              className="canvas-title"
              placeholder="Escribe un título"
              value={block.content}
              onFocus={() => onFocusBlock(block.id)}
              onChange={(event) =>
                onUpdate(
                  block.id,
                  "content",
                  event.target.value
                )
              }
            />
          )}

          {block.type === "text" && (
            <textarea
              className="canvas-text"
              placeholder="Escribe el contenido del correo"
              rows="1"
              value={block.content}
              onFocus={() => onFocusBlock(block.id)}
              onChange={(event) =>
                onUpdate(
                  block.id,
                  "content",
                  event.target.value
                )
              }
            />
          )}

          {block.type === "campaignTitle" && (
            <div className="canvas-campaign-title">
              Título de la campaña
            </div>
          )}

          {block.type === "campaignContent" && (
            <div className="canvas-campaign-content">
              Contenido de la campaña
            </div>
          )}

          {block.type === "image" && (
            <div className="canvas-image-editor">
              <input
                type="url"
                placeholder="Pega la dirección de la imagen"
                value={block.url}
                onChange={(event) =>
                  onUpdate(
                    block.id,
                    "url",
                    event.target.value
                  )
                }
              />

              {block.url && (
                <img src={block.url} alt={block.alt} />
              )}
            </div>
          )}

          {block.type === "button" && (
            <div className="canvas-button-editor">
              <input
                value={block.content}
                onChange={(event) =>
                  onUpdate(
                    block.id,
                    "content",
                    event.target.value
                  )
                }
              />

              <input
                type="url"
                placeholder="Enlace del botón"
                value={block.url}
                onChange={(event) =>
                  onUpdate(
                    block.id,
                    "url",
                    event.target.value
                  )
                }
              />

              <span>{block.content}</span>
            </div>
          )}
        </div>
      ))}
    </div>
  );
}

export default PreviewCanvas;