export function createBlock(type) {
  const id = crypto.randomUUID();

  if (type === "title") {
    return {
      id,
      type,
      content: ""
    };
  }

  if (type === "text") {
    return {
      id,
      type,
      content: ""
    };
  }

  if (type === "campaignTitle") {
    return {
      id,
      type,
      content: "{{CAMPAIGN_NAME}}"
    };
  }

  if (type === "campaignContent") {
    return {
      id,
      type,
      content: "{{CAMPAIGN_CONTENT}}"
    };
  }

  if (type === "image") {
    return {
      id,
      type,
      url: "",
      alt: "Imagen de la plantilla"
    };
  }

  return {
    id,
    type: "button",
    content: "Ver más",
    url: "#"
  };
}

//Esta funcion busca dentro del HTML los atributos que ya fueron generados
export function parseHtmlToBlocks(html) {
  if (!html?.trim()) {
    return [];

    
  }

  const documentHtml = new DOMParser().parseFromString(
    html,
    "text/html"
  );

  const htmlBlocks = [
    ...documentHtml.querySelectorAll("[data-block-type]")
  ];

    if (htmlBlocks.length === 0) {
    const oldContent = documentHtml.body.textContent.trim();

    if (oldContent) {
      return [
        {
          id: crypto.randomUUID(),
          type: "text",
          content: oldContent
        }
      ];
    }

    return [];
  }

  return htmlBlocks.map((element) => {
    const type = element.dataset.blockType;
    const id = crypto.randomUUID();

    if (type === "title") {
      return {
        id,
        type: "title",
        content: element.textContent.trim()
      };
    }

    if (type === "text") {
      return {
        id,
        type: "text",
        content: element.textContent.trim()
      };
    }

    if (type === "campaignTitle") {
      return {
        id,
        type: "campaignTitle",
        content: "{{CAMPAIGN_NAME}}"
      };
    }

    if (type === "campaignContent") {
      return {
        id,
        type: "campaignContent",
        content: "{{CAMPAIGN_CONTENT}}"
      };
    }

    if (type === "image") {
      return {
        id,
        type: "image",
        url: element.getAttribute("src") ?? "",
        alt: element.getAttribute("alt") ?? ""
      };
    }

    if (type === "button") {
      const link = element.querySelector("a");

      return {
        id,
        type: "button",
        content: link?.textContent.trim() ?? "Ver más",
        url: link?.getAttribute("href") ?? "#"
      };
    }

    return null;
  }).filter(Boolean);
}

function escapeHtml(value = "") {
  return value
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

export function generateHtml(blocks) {
  const content = blocks
    .map((block) => {
      if (block.type === "title") {
        return `
          <h1
            data-block-type="title"
            style="
              margin: 0 0 20px;
              color: #222222;
              font-family: Arial, sans-serif;
              font-size: 30px;
              text-align: center;
            "
          >
            ${escapeHtml(block.content)}
          </h1>
        `;
      }

      if (block.type === "campaignTitle") {
        return `
          <h1
            data-block-type="campaignTitle"
            style="
              margin: 0 0 20px;
              color: #222222;
              font-family: Arial, sans-serif;
              font-size: 30px;
              text-align: center;
            "
          >
            {{CAMPAIGN_NAME}}
          </h1>
        `;
      }

      if (block.type === "campaignContent") {
        return `
          <div
            data-block-type="campaignContent"
            style="
              min-height: 160px;
              margin: 20px 0;
              padding: 24px;
              border: 2px dashed #3fc3c1;
              color: #777777;
              font-family: Arial, sans-serif;
              text-align: center;
            "
          >
            {{CAMPAIGN_CONTENT}}
          </div>
        `;
      }

      if (block.type === "text") {
        return `
          <p
            data-block-type="text"
            style="
              margin: 0 0 20px;
              color: #444444;
              font-family: Arial, sans-serif;
              font-size: 16px;
              line-height: 1.6;
              white-space: pre-wrap;
            "
          >${escapeHtml(block.content)}</p>`;
      }

      if (block.type === "image") {
        if (!block.url.trim()) {
          return "";
        }

        return `
          <img
            data-block-type="image"
            src="${escapeHtml(block.url)}"
            alt="${escapeHtml(block.alt)}"
            style="
              display: block;
              width: 100%;
              max-width: 600px;
              height: auto;
              margin: 0 auto 20px;
            "
          />
        `;
      }

      if (block.type === "button") {
        return `
          <div
            data-block-type="button"
            style="margin: 20px 0; text-align: center;"
          >
            <a
              href="${escapeHtml(block.url)}"
              style="
                display: inline-block;
                padding: 12px 26px;
                border-radius: 24px;
                background-color: #3fc3c1;
                color: white;
                font-family: Arial, sans-serif;
                text-decoration: none;
              "
            >
              ${escapeHtml(block.content)}
            </a>
          </div>
        `;
      }

      return "";
    })
    .join("");

  return `
    <div
      style="
        min-height: 100%;
        padding: 30px;
        background-color: #f3f3f3;
      "
    >
      <div
        style="
          max-width: 650px;
          margin: 0 auto;
          padding: 30px;
          background-color: white;
        "
      >
        ${content}
      </div>
    </div>
  `;
}