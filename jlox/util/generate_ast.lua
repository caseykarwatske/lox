-- infile Format:
-- return {
--   [subclass name] = {
--     "[attribute type] [attribute name]",
--     ...
--   },
--   ...
-- }

if #arg ~= 3 then
  print("Usage: generate_ast [base class] [infile] [outfile]")
  os.exit(64)
end

local baseClass = arg[1]
local infile = dofile(arg[2])
local outfile = assert(io.open(arg[3], "w"))

function generate_classes()
  code = ("abstract class %s {\n"):format(baseClass) 

  for className, classAttributes in pairs(infile) do
    -- Begin class definition
    code = code .. ("\tstatic class %s {\n"):format(tostring(className))

    -- Generate attributes
    for i, attribute in ipairs(classAttributes) do
      code = code .. ("\t\tprivate %s;\n"):format(tostring(attribute))
    end

    code = code .. ("\n")

    -- Generate constructor
    code = code .. ("\t\tpublic %s("):format(className)
    for i, attribute in ipairs(classAttributes) do 
      if i == (#classAttributes) then
        code = code .. tostring(attribute) .. ") {\n"
      else
        code = code .. tostring(attribute) .. ", " 
      end
    end

    for i, attribute in ipairs(classAttributes) do
      local attributeFields = {}
      for field in attribute:gmatch("%S+") do
        attributeFields[#attributeFields + 1] = field
      end
      code = code .. ("\t\t\tthis.%s = %s;\n"):format(attributeFields[2], attributeFields[2])
    end
    code = code .. "\t\t}\n"

    -- End class definition
    code = code .. "\t}\n\n"
  end

  code = code:sub(1, -2) .. "}"

  return code
end

outfile:write(generate_classes())
outfile:close()
os.exit(0)
