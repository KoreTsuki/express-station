const IMAGE_SUFFIX_REG = /\.(png|jpe?g|gif|bmp|webp|svg)$/i;

const buildPreviewUrl = (rawUrl: string) => `/api/file/preview?url=${encodeURIComponent(rawUrl)}`;

export const resolveFileUrl = (url?: string) => {
  if (!url) {
    return "";
  }
  if (/^https?:\/\//i.test(url)) {
    return url;
  }
  if (url.startsWith("/api/file/preview")) {
    return url;
  }
  if (url.startsWith("/api/uploads/") || url.startsWith("/uploads/")) {
    return buildPreviewUrl(url);
  }
  if (/^[a-zA-Z]:\\/.test(url) || url.startsWith("\\\\")) {
    return buildPreviewUrl(url);
  }
  return buildPreviewUrl(url);
};

export const isImageUrl = (url?: string) => {
  if (!url) {
    return false;
  }
  return IMAGE_SUFFIX_REG.test(url.split("?")[0]);
};
