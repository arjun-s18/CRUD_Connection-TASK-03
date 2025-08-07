create database IPM;
use IPM;
create table Movie(Id int Auto_Increment primary key,Name varchar(250) not null,Language varchar(200) not null,Tic_Price decimal(10,2) not null);
select * from Movie;
drop table Movie;