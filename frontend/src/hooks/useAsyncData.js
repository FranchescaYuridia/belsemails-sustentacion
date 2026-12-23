import { useCallback, useEffect, useState } from "react";

// Carga datos al abrir una pantalla y permite volver a cargarlos (reload) despues de guardar o borrar.
// "loader" debe ser una funcion estable (definida fuera del componente o con useCallback).
export function useAsyncData(loader) {
  const [state, setState] = useState({
    data: null,
    error: "",
    loading: true
  });
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let ignore = false;

    loader()
      .then((data) => {
        if (!ignore) {
          setState({ data, error: "", loading: false });
        }
      })
      .catch((error) => {
        if (!ignore) {
          setState({ data: null, error: error.message, loading: false });
        }
      });

    // Si la pantalla se cierra antes de que responda el servidor, se ignora la respuesta.
    return () => {
      ignore = true;
    };
  }, [loader, reloadKey]);

  const reload = useCallback(() => setReloadKey((key) => key + 1), []);

  return { ...state, reload };
}
