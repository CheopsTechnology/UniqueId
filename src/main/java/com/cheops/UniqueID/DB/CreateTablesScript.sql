--create the employee table
create table employee (
   id bigint NOT NULL IDENTITY(1,1) PRIMARY KEY,
   no varchar(50) NOT NULL,
   employeeType varchar(50),
   firstName varchar(250),
   lastName varchar(250),
   companyName varchar(250),
   inServiceDate Date,
   creationDate Date
);

create table employee (id bigint NOT NULL IDENTITY(1,1) PRIMARY KEY, no varchar(50) NOT NULL, employeeType varchar(50), firstName varchar(250), lastName varchar(250), companyName varchar(250), inServiceDate Date, creationDate Date);

--create User table
create table userTable (
   id bigint NOT NULL IDENTITY(1,1) PRIMARY KEY,
   userName varchar(250),
   password varchar(250),
   canCreateEmployee varchar(10),
   canSearchEmployee varchar(10),
   canUpdateEmployee varchar(10),
   canManageAlias varchar(10),
   canCreateNewUser varchar(10),
   canImportEmployees varchar(10)
);

create table userTable (id bigint NOT NULL IDENTITY(1,1) PRIMARY KEY, userName varchar(250), password varchar(250), canCreateEmployee varchar(10), canSearchEmployee varchar(10), canUpdateEmployee varchar(10), canManageAlias varchar(10), canCreateNewUser varchar(10), canImportEmployees varchar(10));

--Create employeeAlias
create table employeeAlias (
   employeeNo varchar(50),
   aliasName varchar(250),
);

create table employeeAlias (employeeNo varchar(50), aliasName varchar(250));

--insert the admin user into the employee table
insert into userTable(userName, password, canCreateEmployee, canSearchEmployee, canUpdateEmployee, canManageAlias, canCreateNewUser, canImportEmployees) values ('admin', '21232f297a57a5a743894a0e4a801fc3', 'true', 'true', 'true', 'true', 'true', 'true');