FROM node:20 AS build-stage

WORKDIR /app

COPY package*.json ./

ARG VITE_API_URL
ARG VITE_AUTH_URL
ARG VITE_PROFILE_API_URL
ARG VITE_TOUR_API_URL
ARG VITE_FLIGHT_API_URL
ARG VITE_INSURANCE_API_URL

ENV VITE_API_URL=$VITE_API_URL
ENV VITE_AUTH_URL=$VITE_AUTH_URL
ENV VITE_PROFILE_API_URL=$VITE_PROFILE_API_URL
ENV VITE_TOUR_API_URL=$VITE_TOUR_API_URL
ENV VITE_FLIGHT_API_URL=$VITE_FLIGHT_API_URL
ENV VITE_INSURANCE_API_URL=$VITE_INSURANCE_API_URL

RUN npm ci

COPY . .

RUN echo "VITE_API_URL=$VITE_API_URL" > .env.production && \
    echo "VITE_AUTH_URL=$VITE_AUTH_URL" >> .env.production && \
    echo "VITE_PROFILE_API_URL=$VITE_PROFILE_API_URL" >> .env.production && \
    echo "VITE_TOUR_API_URL=$VITE_TOUR_API_URL" >> .env.production && \
    echo "VITE_FLIGHT_API_URL=$VITE_FLIGHT_API_URL" >> .env.production && \
    echo "VITE_INSURANCE_API_URL=$VITE_INSURANCE_API_URL" >> .env.production

RUN npm run build

FROM nginx:alpine

RUN rm -rf /usr/share/nginx/html/*

COPY --from=build-stage /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]