FROM amazoncorretto:11.0.19
EXPOSE 8080
ENV PORT=8080

ENV TZ=America/Mexico_City

COPY target/plataforma-timbrado-next-technologies*.jar  plataforma-timbrado-next-technologies.jar
CMD java -Duser.timezone=America/Mexico_City -jar plataforma-timbrado-next-technologies.jar