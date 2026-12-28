
import { useState } from "react";
import {
  Link2,
  Copy,
  ExternalLink,
  BarChart3,
  MousePointerClick,
  Link,
  Trash2
} from "lucide-react";

export default function Dashboard() {
  const [url, setUrl] = useState("");
  const [shortUrl, setShortUrl] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [urls, setUrls] = useState([]);

  const shortenUrl = async (e) => {
    e.preventDefault();
    setError("");
    setShortUrl("");

    if (!url.startsWith("http://") && !url.startsWith("https://")) {
      setError("Enter a valid URL starting with http:// or https://");
      return;
    }

    setLoading(true);

    try {
      const response = await fetch("/api/urls/shorten", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Idempotency-Key": crypto.randomUUID()
        },
        body: JSON.stringify({ originalUrl: url })
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "Unable to shorten URL");
      }

      const displayUrl = `${window.location.origin}/${data.shortCode}`;

      setShortUrl(displayUrl);

      setUrls((previous) => [
        { ...data, shortUrl: displayUrl },
        ...previous
      ]);

      setUrl("");
    } catch (err) {
      setError(err.message || "Could not connect to backend");
    } finally {
      setLoading(false);
    }
  };

  const copyUrl = async (value) => {
    try {
      await navigator.clipboard.writeText(value);
    } catch {
      setError("Unable to copy URL. Please copy it manually.");
    }
  };

  const deleteUrl = async (shortCode) => {
    try {
      const response = await fetch(
        `/api/urls/${shortCode}`,
        { method: "DELETE" }
      );

      if (!response.ok) {
        throw new Error("Delete failed");
      }

      setUrls((previous) =>
        previous.filter((item) => item.shortCode !== shortCode)
      );
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="app">
      <aside className="sidebar">
        <h2><Link2 /> LinkFlow</h2>

        <p className="side-label">WORKSPACE</p>

        <div className="nav active">
          <BarChart3 size={18} /> Dashboard
        </div>

        <div className="nav">
          <Link size={18} /> My URLs
        </div>

        <div className="nav">
          <MousePointerClick size={18} /> Analytics
        </div>

        <div className="sidebar-bottom">
          URL Management Platform
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <h1>Dashboard</h1>
            <p>Manage and track your shortened links.</p>
          </div>

          <span className="status">● System online</span>
        </header>

        <section className="stats">
          <div className="stat-card">
            <Link size={22} />
            <p>Total URLs created</p>
            <h2>{urls.length}</h2>
          </div>

          <div className="stat-card">
            <MousePointerClick size={22} />
            <p>Tracked links</p>
            <h2>{urls.length}</h2>
          </div>

          <div className="stat-card">
            <BarChart3 size={22} />
            <p>Platform status</p>
            <h2 className="online">Online</h2>
          </div>
        </section>

        <section className="shortener-card">
          <h2><Link2 /> Create a short link</h2>
          <p>Convert a long URL into a simple, shareable link.</p>

          <form onSubmit={shortenUrl}>
            <label>Destination URL</label>

            <input
              type="url"
              placeholder="https://example.com/your-long-url"
              value={url}
              onChange={(e) => setUrl(e.target.value)}
              required
            />

            <button disabled={loading}>
              {loading ? "Creating..." : "Shorten URL"}
            </button>
          </form>

          {error && <p className="error">{error}</p>}

          {shortUrl && (
            <div className="result">
              <div>
                <small>Your short URL</small>
                <strong>{shortUrl}</strong>
              </div>

              <button
                onClick={() => copyUrl(shortUrl)}
                type="button"
              >
                <Copy size={16} /> Copy
              </button>

              <a href={shortUrl} target="_blank" rel="noreferrer">
                <ExternalLink size={17} />
              </a>
            </div>
          )}
        </section>

        <section className="table-card">
          <h2>Recently created links</h2>

          {urls.length === 0 ? (
            <p className="empty">
              No links created in this session yet.
            </p>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Original URL</th>
                    <th>Short URL</th>
                    <th>Actions</th>
                  </tr>
                </thead>

                <tbody>
                  {urls.map((item) => (
                    <tr key={item.shortCode}>
                      <td className="original">
                        {item.originalUrl}
                      </td>

                      <td>{item.shortUrl}</td>

                      <td>
                        <button
                          className="icon-button"
                          onClick={() => copyUrl(item.shortUrl)}
                          title="Copy"
                        >
                          <Copy size={16} />
                        </button>

                        <button
                          className="icon-button delete"
                          onClick={() => deleteUrl(item.shortCode)}
                          title="Delete"
                        >
                          <Trash2 size={16} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
