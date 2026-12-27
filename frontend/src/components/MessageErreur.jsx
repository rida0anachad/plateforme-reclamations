// Affiche une erreur de l'API : message + détails par champ (réponses 400 de validation)
export default function MessageErreur({ erreur }) {
  if (!erreur) return null;
  const details = erreur.details ? Object.values(erreur.details) : [];
  return (
    <div className="alert alert-danger" role="alert">
      <div>{erreur.message}</div>
      {details.length > 0 && (
        <ul className="mb-0 mt-1">
          {details.map((d, i) => (
            <li key={i}>{d}</li>
          ))}
        </ul>
      )}
    </div>
  );
}
